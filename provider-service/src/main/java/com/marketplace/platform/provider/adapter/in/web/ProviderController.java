package com.marketplace.platform.provider.adapter.in.web;

import com.marketplace.platform.common.dto.PageResponse;
import com.marketplace.platform.provider.application.ProviderApplicationService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/providers")
@RequiredArgsConstructor
public class ProviderController {

    private static final Logger log = LogManager.getLogger(ProviderController.class);
    private final ProviderApplicationService providerService;

    @GetMapping
    public ResponseEntity<PageResponse<ProviderApplicationService.ProviderListDto>> list(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String pincode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("List providers categoryId={} pincode={} page={} size={}", categoryId, pincode, page, size);
        return ResponseEntity.ok(providerService.list(categoryId, pincode, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProviderApplicationService.ProviderDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(providerService.getById(id));
    }

    @GetMapping("/me")
    public ResponseEntity<ProviderApplicationService.ProviderDto> getMe(@RequestHeader("X-Auth-Id") UUID authId) {
        return ResponseEntity.ok(providerService.getMe(authId));
    }

    @PutMapping("/me")
    public ResponseEntity<ProviderApplicationService.ProviderDto> updateMe(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody ProviderApplicationService.UpdateProviderCommand command) {
        return ResponseEntity.ok(providerService.updateMe(authId, command));
    }

    @GetMapping("/me/availability")
    public ResponseEntity<List<ProviderApplicationService.AvailabilitySlotDto>> getAvailability(
            @RequestHeader("X-Auth-Id") UUID authId) {
        return ResponseEntity.ok(providerService.getAvailability(authId));
    }

    @PutMapping("/me/availability")
    public ResponseEntity<List<ProviderApplicationService.AvailabilitySlotDto>> setAvailability(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody List<ProviderApplicationService.AvailabilitySlotDto> slots) {
        return ResponseEntity.ok(providerService.setAvailability(authId, slots));
    }

    @GetMapping("/me/service-areas")
    public ResponseEntity<List<ProviderApplicationService.ServiceAreaDto>> getServiceAreas(
            @RequestHeader("X-Auth-Id") UUID authId) {
        return ResponseEntity.ok(providerService.getServiceAreas(authId));
    }

    @PutMapping("/me/service-areas")
    public ResponseEntity<List<ProviderApplicationService.ServiceAreaDto>> setServiceAreas(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody List<ProviderApplicationService.ServiceAreaDto> areas) {
        return ResponseEntity.ok(providerService.setServiceAreas(authId, areas));
    }

    @GetMapping("/me/categories")
    public ResponseEntity<List<UUID>> getMyCategories(@RequestHeader("X-Auth-Id") UUID authId) {
        return ResponseEntity.ok(providerService.getMyCategoryIds(authId));
    }

    @PutMapping("/me/categories")
    public ResponseEntity<List<UUID>> setMyCategories(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody List<UUID> categoryIds) {
        return ResponseEntity.ok(providerService.setMyCategoryIds(authId, categoryIds));
    }
}
