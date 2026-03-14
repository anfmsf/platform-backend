package com.marketplace.platform.catalog.adapter.in.web;

import com.marketplace.platform.catalog.application.CatalogApplicationService;
import com.marketplace.platform.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogApplicationService catalogService;

    @GetMapping("/categories")
    public ResponseEntity<?> listCategories() {
        return ResponseEntity.ok(catalogService.listCategories());
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<?> getCategory(@PathVariable UUID id) {
        return ResponseEntity.ok(catalogService.getCategory(id));
    }

    @GetMapping("/services")
    public ResponseEntity<PageResponse<CatalogApplicationService.ServiceItemDto>> listServices(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(catalogService.listServices(categoryId, PageRequest.of(page, size)));
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<?> getService(@PathVariable UUID id) {
        return ResponseEntity.ok(catalogService.getService(id));
    }
}
