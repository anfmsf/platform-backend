package com.marketplace.platform.auth.application;

import com.marketplace.platform.common.dto.PageResponse;
import com.marketplace.platform.common.exception.ResourceNotFoundException;
import com.marketplace.platform.auth.adapter.out.persistence.UserRepository;
import com.marketplace.platform.auth.adapter.out.persistence.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthAdminService {

    private final UserRepository userRepository;

    public PageResponse<UserAdminDto> listUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        var p = userRepository.findAll(pageable);
        var content = p.getContent().stream()
                .map(AuthAdminService::toDto)
                .toList();
        return PageResponse.<UserAdminDto>builder()
                .content(content)
                .totalElements(p.getTotalElements())
                .totalPages(p.getTotalPages())
                .size(p.getSize())
                .number(p.getNumber())
                .build();
    }

    @Transactional
    public UserAdminDto setEnabled(UUID id, boolean enabled) {
        UserEntity e = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        e.setEnabled(enabled);
        e = userRepository.save(e);
        return toDto(e);
    }

    private static UserAdminDto toDto(UserEntity e) {
        UserAdminDto dto = new UserAdminDto();
        dto.setId(e.getId());
        dto.setEmail(e.getEmail());
        dto.setRole(e.getRole());
        dto.setEnabled(e.getEnabled());
        dto.setCreatedAt(e.getCreatedAt() != null ? e.getCreatedAt().toString() : null);
        return dto;
    }

    @lombok.Data
    public static class UserAdminDto {
        private UUID id;
        private String email;
        private String role;
        private Boolean enabled;
        private String createdAt;
    }

    @lombok.Data
    public static class SetEnabledRequest {
        private boolean enabled;
    }
}
