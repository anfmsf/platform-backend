package com.marketplace.platform.auth.adapter.in.web;

import com.marketplace.platform.auth.application.AuthAdminService;
import com.marketplace.platform.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuthAdminController {

    private final AuthAdminService authAdminService;

    @GetMapping("/users")
    public ResponseEntity<PageResponse<AuthAdminService.UserAdminDto>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(authAdminService.listUsers(page, size));
    }

    @PatchMapping("/users/{id}/enabled")
    public ResponseEntity<AuthAdminService.UserAdminDto> setUserEnabled(
            @PathVariable UUID id,
            @RequestBody AuthAdminService.SetEnabledRequest body) {
        return ResponseEntity.ok(authAdminService.setEnabled(id, body.isEnabled()));
    }
}
