package com.marketplace.platform.user.adapter.in.web;

import com.marketplace.platform.user.application.CustomerService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class CustomerController {

    private static final Logger log = LogManager.getLogger(CustomerController.class);
    private final CustomerService customerService;

    @GetMapping("/me")
    public ResponseEntity<CustomerService.CustomerDto> getMe(@RequestHeader("X-Auth-Id") UUID authId) {
        log.debug("Get me authId={}", authId);
        return ResponseEntity.ok(customerService.getByAuthId(authId));
    }

    @PutMapping("/me")
    public ResponseEntity<CustomerService.CustomerDto> updateMe(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody CustomerService.UpdateCustomerCommand command) {
        return ResponseEntity.ok(customerService.update(authId, command));
    }

    @GetMapping("/me/addresses")
    public ResponseEntity<?> getMyAddresses(@RequestHeader("X-Auth-Id") UUID authId) {
        return ResponseEntity.ok(customerService.getAddresses(authId));
    }

    @PostMapping("/me/addresses")
    public ResponseEntity<?> addAddress(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody CustomerService.CreateAddressCommand command) {
        return ResponseEntity.status(201).body(customerService.addAddress(authId, command));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerService.CustomerDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(customerService.getById(id));
    }
}
