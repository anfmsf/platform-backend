package com.marketplace.platform.provider.application;

import com.marketplace.platform.common.dto.PageResponse;
import com.marketplace.platform.common.exception.ResourceNotFoundException;
import com.marketplace.platform.provider.adapter.out.persistence.*;
import com.marketplace.platform.provider.adapter.out.persistence.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProviderApplicationService {

    private static final String ACTIVE = "ACTIVE";

    private final ProviderRepository providerRepository;
    private final ProviderServiceRepository providerServiceRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final ServiceAreaRepository serviceAreaRepository;

    // ---------- List providers (public) ----------

    public PageResponse<ProviderListDto> list(UUID categoryId, String pincode, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Set<UUID> filterIds = null;
        if (categoryId != null) {
            filterIds = new HashSet<>(providerServiceRepository.findDistinctProviderIdsByCategoryId(categoryId));
        }
        if (pincode != null && !pincode.isBlank()) {
            Set<UUID> byPincode = new HashSet<>(serviceAreaRepository.findDistinctProviderIdsByPincode(pincode.trim()));
            filterIds = filterIds == null ? byPincode : filterIds.stream().filter(byPincode::contains).collect(Collectors.toSet());
        }
        if (filterIds != null && filterIds.isEmpty()) {
            return PageResponse.<ProviderListDto>builder()
                    .content(Collections.emptyList())
                    .totalElements(0)
                    .totalPages(0)
                    .size(size)
                    .number(page)
                    .build();
        }

        Page<ProviderEntity> providerPage = filterIds == null
                ? providerRepository.findByStatus(ACTIVE, pageable)
                : providerRepository.findByIdInAndStatus(filterIds, ACTIVE, pageable);

        List<ProviderEntity> providers = providerPage.getContent();
        Set<UUID> providerIds = providers.stream().map(ProviderEntity::getId).collect(Collectors.toSet());
        Map<UUID, List<UUID>> categoriesByProvider = loadCategoryIdsByProvider(providerIds);
        Map<UUID, List<String>> pincodesByProvider = loadPincodesByProvider(providerIds);

        List<ProviderListDto> content = providers.stream()
                .map(p -> toListDto(p, categoriesByProvider.getOrDefault(p.getId(), List.of()), pincodesByProvider.getOrDefault(p.getId(), List.of())))
                .toList();

        return PageResponse.<ProviderListDto>builder()
                .content(content)
                .totalElements(providerPage.getTotalElements())
                .totalPages(providerPage.getTotalPages())
                .size(providerPage.getSize())
                .number(providerPage.getNumber())
                .build();
    }

    private Map<UUID, List<UUID>> loadCategoryIdsByProvider(Set<UUID> providerIds) {
        if (providerIds.isEmpty()) return Map.of();
        return providerServiceRepository.findByProviderIdIn(providerIds).stream()
                .collect(Collectors.groupingBy(ProviderServiceEntity::getProviderId,
                        Collectors.mapping(ProviderServiceEntity::getCategoryId, Collectors.toList())));
    }

    private Map<UUID, List<String>> loadPincodesByProvider(Set<UUID> providerIds) {
        if (providerIds.isEmpty()) return Map.of();
        return serviceAreaRepository.findByProviderIdIn(providerIds).stream()
                .collect(Collectors.groupingBy(ServiceAreaEntity::getProviderId,
                        Collectors.mapping(ServiceAreaEntity::getPincode, Collectors.toList())));
    }

    private static ProviderListDto toListDto(ProviderEntity p, List<UUID> categoryIds, List<String> pincodes) {
        ProviderListDto dto = new ProviderListDto();
        dto.setId(p.getId());
        dto.setBusinessName(p.getBusinessName());
        dto.setFirstName(p.getFirstName());
        dto.setLastName(p.getLastName());
        dto.setServiceCategoryIds(categoryIds);
        dto.setPincodes(pincodes);
        return dto;
    }

    // ---------- Admin: list all providers (any status), set status ----------

    public PageResponse<ProviderListDto> listAllForAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProviderEntity> providerPage = providerRepository.findAll(pageable);
        List<ProviderEntity> providers = providerPage.getContent();
        Set<UUID> providerIds = providers.stream().map(ProviderEntity::getId).collect(Collectors.toSet());
        Map<UUID, List<UUID>> categoriesByProvider = loadCategoryIdsByProvider(providerIds);
        Map<UUID, List<String>> pincodesByProvider = loadPincodesByProvider(providerIds);
        List<ProviderListDto> content = providers.stream()
                .map(p -> {
                    ProviderListDto dto = toListDto(p, categoriesByProvider.getOrDefault(p.getId(), List.of()), pincodesByProvider.getOrDefault(p.getId(), List.of()));
                    dto.setStatus(p.getStatus());
                    return dto;
                })
                .toList();
        return PageResponse.<ProviderListDto>builder()
                .content(content)
                .totalElements(providerPage.getTotalElements())
                .totalPages(providerPage.getTotalPages())
                .size(providerPage.getSize())
                .number(providerPage.getNumber())
                .build();
    }

    @Transactional
    public ProviderDto setStatus(UUID providerId, String status) {
        if (status == null || !List.of("ACTIVE", "SUSPENDED", "PENDING_VERIFICATION").contains(status)) {
            throw new IllegalArgumentException("Invalid status. Use ACTIVE, SUSPENDED, or PENDING_VERIFICATION");
        }
        ProviderEntity e = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        e.setStatus(status);
        e = providerRepository.save(e);
        return toDto(e);
    }

    // ---------- Get by id / me ----------

    public ProviderDto getById(UUID id) {
        ProviderEntity e = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        return toDto(e);
    }

    /**
     * Returns the provider profile for this auth user, creating a placeholder row on first access
     * (same as first PUT /providers/me) so GET /providers/me works for newly registered providers.
     */
    @Transactional
    public ProviderDto getMe(UUID authId) {
        return toDto(ensureProviderForAuth(authId));
    }

    // ---------- Update profile ----------

    @Transactional
    public ProviderDto updateMe(UUID authId, UpdateProviderCommand command) {
        ProviderEntity e = providerRepository.findByAuthId(authId).orElse(null);
        if (e == null) {
            try {
                e = providerRepository.save(createNewProviderEntity(authId, command));
                return toDto(e);
            } catch (DataIntegrityViolationException ex) {
                e = providerRepository.findByAuthId(authId)
                        .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
            }
        }
        if (command != null) {
            if (command.getBusinessName() != null) e.setBusinessName(command.getBusinessName());
            if (command.getFirstName() != null) e.setFirstName(command.getFirstName());
            if (command.getLastName() != null) e.setLastName(command.getLastName());
            if (command.getPhone() != null) e.setPhone(command.getPhone());
            if (command.getEmail() != null) e.setEmail(command.getEmail());
            e = providerRepository.save(e);
        }
        return toDto(e);
    }

    private ProviderEntity createNewProviderEntity(UUID authId, UpdateProviderCommand command) {
        return ProviderEntity.builder()
                .authId(authId)
                .businessName(command != null ? command.getBusinessName() : null)
                .firstName(command != null && command.getFirstName() != null ? command.getFirstName() : "Provider")
                .lastName(command != null ? command.getLastName() : null)
                .phone(command != null && command.getPhone() != null ? command.getPhone() : "")
                .email(command != null ? command.getEmail() : null)
                .status("PENDING_VERIFICATION")
                .build();
    }

    /**
     * Loads or creates the provider row for this auth user. Handles concurrent first requests
     * (parallel GETs from the UI) via unique constraint retry.
     */
    private ProviderEntity ensureProviderForAuth(UUID authId) {
        Optional<ProviderEntity> existing = providerRepository.findByAuthId(authId);
        if (existing.isPresent()) {
            return existing.get();
        }
        try {
            return providerRepository.save(createNewProviderEntity(authId, null));
        } catch (DataIntegrityViolationException ex) {
            return providerRepository.findByAuthId(authId)
                    .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        }
    }

    // ---------- Availability ----------

    @Transactional
    public List<AvailabilitySlotDto> getAvailability(UUID authId) {
        ProviderEntity p = ensureProviderForAuth(authId);
        return availabilitySlotRepository.findByProviderIdOrderByDayOfWeekAscStartTimeAsc(p.getId()).stream()
                .map(this::toSlotDto)
                .toList();
    }

    @Transactional
    public List<AvailabilitySlotDto> setAvailability(UUID authId, List<AvailabilitySlotDto> slots) {
        ProviderEntity p = ensureProviderForAuth(authId);
        availabilitySlotRepository.deleteByProviderId(p.getId());
        if (slots != null && !slots.isEmpty()) {
            List<AvailabilitySlotEntity> entities = slots.stream()
                    .map(s -> AvailabilitySlotEntity.builder()
                            .providerId(p.getId())
                            .dayOfWeek(s.getDayOfWeek())
                            .startTime(s.getStartTime() != null ? LocalTime.parse(s.getStartTime()) : LocalTime.of(9, 0))
                            .endTime(s.getEndTime() != null ? LocalTime.parse(s.getEndTime()) : LocalTime.of(18, 0))
                            .build())
                    .toList();
            availabilitySlotRepository.saveAll(entities);
        }
        return getAvailability(authId);
    }

    private AvailabilitySlotDto toSlotDto(AvailabilitySlotEntity e) {
        AvailabilitySlotDto dto = new AvailabilitySlotDto();
        dto.setId(e.getId());
        dto.setDayOfWeek(e.getDayOfWeek());
        dto.setStartTime(e.getStartTime().toString());
        dto.setEndTime(e.getEndTime().toString());
        return dto;
    }

    // ---------- Service areas ----------

    @Transactional
    public List<ServiceAreaDto> getServiceAreas(UUID authId) {
        ProviderEntity p = ensureProviderForAuth(authId);
        return serviceAreaRepository.findByProviderId(p.getId()).stream()
                .map(this::toAreaDto)
                .toList();
    }

    @Transactional
    public List<ServiceAreaDto> setServiceAreas(UUID authId, List<ServiceAreaDto> areas) {
        ProviderEntity p = ensureProviderForAuth(authId);
        serviceAreaRepository.deleteByProviderId(p.getId());
        if (areas != null && !areas.isEmpty()) {
            List<ServiceAreaEntity> entities = areas.stream()
                    .filter(a -> a.getPincode() != null && !a.getPincode().trim().isEmpty())
                    .map(a -> ServiceAreaEntity.builder()
                            .providerId(p.getId())
                            .pincode(a.getPincode().trim())
                            .city(a.getCity())
                            .build())
                    .toList();
            serviceAreaRepository.saveAll(entities);
        }
        return getServiceAreas(authId);
    }

    private ServiceAreaDto toAreaDto(ServiceAreaEntity e) {
        ServiceAreaDto dto = new ServiceAreaDto();
        dto.setId(e.getId());
        dto.setPincode(e.getPincode());
        dto.setCity(e.getCity());
        return dto;
    }

    // ---------- Provider services (categories) for /me - so provider can manage which categories they offer ----------

    @Transactional
    public List<UUID> getMyCategoryIds(UUID authId) {
        ProviderEntity p = ensureProviderForAuth(authId);
        return providerServiceRepository.findByProviderId(p.getId()).stream()
                .map(ProviderServiceEntity::getCategoryId)
                .toList();
    }

    @Transactional
    public List<UUID> setMyCategoryIds(UUID authId, List<UUID> categoryIds) {
        ProviderEntity p = ensureProviderForAuth(authId);
        providerServiceRepository.deleteByProviderId(p.getId());
        if (categoryIds != null && !categoryIds.isEmpty()) {
            List<ProviderServiceEntity> entities = categoryIds.stream()
                    .map(cid -> ProviderServiceEntity.builder()
                            .providerId(p.getId())
                            .categoryId(cid)
                            .build())
                    .toList();
            providerServiceRepository.saveAll(entities);
        }
        return getMyCategoryIds(authId);
    }

    private static ProviderDto toDto(ProviderEntity e) {
        ProviderDto dto = new ProviderDto();
        dto.setId(e.getId());
        dto.setAuthId(e.getAuthId());
        dto.setBusinessName(e.getBusinessName());
        dto.setFirstName(e.getFirstName());
        dto.setLastName(e.getLastName());
        dto.setPhone(e.getPhone());
        dto.setEmail(e.getEmail());
        dto.setStatus(e.getStatus());
        return dto;
    }

    // ---------- DTOs and commands ----------

    @lombok.Data
    public static class ProviderDto {
        private UUID id;
        private UUID authId;
        private String businessName;
        private String firstName;
        private String lastName;
        private String phone;
        private String email;
        private String status;
    }

    @lombok.Data
    public static class ProviderListDto {
        private UUID id;
        private String businessName;
        private String firstName;
        private String lastName;
        private List<UUID> serviceCategoryIds;
        private List<String> pincodes;
        private String status; // set only in admin list
    }

    @lombok.Data
    public static class UpdateProviderCommand {
        private String businessName;
        private String firstName;
        private String lastName;
        private String phone;
        private String email;
    }

    @lombok.Data
    public static class AvailabilitySlotDto {
        private UUID id;
        private int dayOfWeek;
        private String startTime;  // "09:00", "18:30"
        private String endTime;
    }

    @lombok.Data
    public static class ServiceAreaDto {
        private UUID id;
        private String pincode;
        private String city;
    }
}
