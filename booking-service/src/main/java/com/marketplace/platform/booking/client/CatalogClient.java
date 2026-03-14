package com.marketplace.platform.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "catalog-service")
public interface CatalogClient {

    @GetMapping("/catalog/services/{id}")
    ServiceDto getService(@PathVariable("id") UUID id);

    record ServiceDto(UUID id, UUID categoryId, String name, BigDecimal basePrice, String currency, Integer estimatedMins) {}
}
