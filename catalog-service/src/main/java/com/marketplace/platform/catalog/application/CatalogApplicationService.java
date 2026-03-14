package com.marketplace.platform.catalog.application;

import com.marketplace.platform.catalog.adapter.out.persistence.CategoryRepository;
import com.marketplace.platform.catalog.adapter.out.persistence.ServiceCatalogRepository;
import com.marketplace.platform.catalog.adapter.out.persistence.entity.CategoryEntity;
import com.marketplace.platform.catalog.adapter.out.persistence.entity.ServiceEntity;
import com.marketplace.platform.common.dto.PageResponse;
import com.marketplace.platform.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogApplicationService {

    private final CategoryRepository categoryRepository;
    private final ServiceCatalogRepository serviceCatalogRepository;

    public List<CategoryDto> listCategories() {
        return categoryRepository.findAll().stream().map(this::toCategoryDto).collect(Collectors.toList());
    }

    public CategoryDto getCategory(UUID id) {
        CategoryEntity e = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toCategoryDto(e);
    }

    public PageResponse<ServiceItemDto> listServices(UUID categoryId, Pageable pageable) {
        Page<ServiceEntity> page = categoryId != null
                ? serviceCatalogRepository.findByCategoryId(categoryId, pageable)
                : serviceCatalogRepository.findAll(pageable);
        List<ServiceItemDto> content = page.getContent().stream().map(this::toServiceDto).collect(Collectors.toList());
        return PageResponse.<ServiceItemDto>builder()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .size(page.getSize())
                .number(page.getNumber())
                .build();
    }

    public ServiceItemDto getService(UUID id) {
        ServiceEntity e = serviceCatalogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        return toServiceDto(e);
    }

    private CategoryDto toCategoryDto(CategoryEntity e) {
        CategoryDto dto = new CategoryDto();
        dto.setId(e.getId());
        dto.setCode(e.getCode());
        dto.setName(e.getName());
        dto.setDescription(e.getDescription());
        return dto;
    }

    private ServiceItemDto toServiceDto(ServiceEntity e) {
        ServiceItemDto dto = new ServiceItemDto();
        dto.setId(e.getId());
        dto.setCategoryId(e.getCategoryId());
        dto.setCode(e.getCode());
        dto.setName(e.getName());
        dto.setDescription(e.getDescription());
        dto.setBasePrice(e.getBasePrice());
        dto.setCurrency(e.getCurrency());
        dto.setEstimatedMins(e.getEstimatedMins());
        return dto;
    }

    @lombok.Data
    public static class CategoryDto {
        private UUID id;
        private String code;
        private String name;
        private String description;
    }

    @lombok.Data
    public static class ServiceItemDto {
        private UUID id;
        private UUID categoryId;
        private String code;
        private String name;
        private String description;
        private java.math.BigDecimal basePrice;
        private String currency;
        private Integer estimatedMins;
    }
}
