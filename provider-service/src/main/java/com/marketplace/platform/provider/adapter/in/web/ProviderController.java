package com.marketplace.platform.provider.adapter.in.web;

import com.marketplace.platform.provider.adapter.out.persistence.ProviderRepository;
import com.marketplace.platform.provider.adapter.out.persistence.entity.ProviderEntity;
import com.marketplace.platform.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/providers")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderRepository providerRepository;

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        ProviderEntity e = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        return ResponseEntity.ok(toDto(e));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe(@RequestHeader("X-Auth-Id") UUID authId) {
        ProviderEntity e = providerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        return ResponseEntity.ok(toDto(e));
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

    @lombok.Data
    static class ProviderDto {
        private UUID id;
        private UUID authId;
        private String businessName;
        private String firstName;
        private String lastName;
        private String phone;
        private String email;
        private String status;
    }
}
