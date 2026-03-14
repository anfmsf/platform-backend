package com.marketplace.platform.provider.adapter.in.web;

import com.marketplace.platform.common.dto.PageResponse;
import com.marketplace.platform.provider.application.ProviderApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/providers/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ProviderAdminController {

    private final ProviderApplicationService providerService;

    @GetMapping
    public ResponseEntity<PageResponse<ProviderApplicationService.ProviderListDto>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(providerService.listAllForAdmin(page, size));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProviderApplicationService.ProviderDto> setStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body) {
        String status = body != null ? body.get("status") : null;
        return ResponseEntity.ok(providerService.setStatus(id, status));
    }
}
