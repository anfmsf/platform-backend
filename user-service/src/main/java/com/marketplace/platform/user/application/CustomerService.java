package com.marketplace.platform.user.application;

import com.marketplace.platform.common.exception.ResourceNotFoundException;
import com.marketplace.platform.user.adapter.out.persistence.AddressRepository;
import com.marketplace.platform.user.adapter.out.persistence.CustomerRepository;
import com.marketplace.platform.user.adapter.out.persistence.entity.AddressEntity;
import com.marketplace.platform.user.adapter.out.persistence.entity.CustomerEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;

    public CustomerDto getByAuthId(UUID authId) {
        CustomerEntity e = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return toDto(e);
    }

    public CustomerDto getById(UUID id) {
        CustomerEntity e = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return toDto(e);
    }

    @Transactional
    public CustomerDto create(UUID authId, CreateCustomerCommand command) {
        CustomerEntity e = CustomerEntity.builder()
                .authId(authId)
                .firstName(command.getFirstName())
                .lastName(command.getLastName())
                .phone(command.getPhone())
                .build();
        e = customerRepository.save(e);
        return toDto(e);
    }

    @Transactional
    public CustomerDto update(UUID authId, UpdateCustomerCommand command) {
        CustomerEntity e = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (command.getFirstName() != null) e.setFirstName(command.getFirstName());
        if (command.getLastName() != null) e.setLastName(command.getLastName());
        if (command.getPhone() != null) e.setPhone(command.getPhone());
        e = customerRepository.save(e);
        return toDto(e);
    }

    public List<AddressDto> getAddresses(UUID authId) {
        CustomerEntity c = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return addressRepository.findByCustomerIdOrderByIsDefaultDesc(c.getId()).stream()
                .map(this::toAddressDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AddressDto addAddress(UUID authId, CreateAddressCommand command) {
        CustomerEntity c = customerRepository.findByAuthId(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        AddressEntity a = AddressEntity.builder()
                .customerId(c.getId())
                .type(command.getType())
                .line1(command.getLine1())
                .line2(command.getLine2())
                .city(command.getCity())
                .state(command.getState())
                .pincode(command.getPincode())
                .isDefault(command.getIsDefault() != null && command.getIsDefault())
                .build();
        a = addressRepository.save(a);
        return toAddressDto(a);
    }

    private CustomerDto toDto(CustomerEntity e) {
        CustomerDto dto = new CustomerDto();
        dto.setId(e.getId());
        dto.setAuthId(e.getAuthId());
        dto.setFirstName(e.getFirstName());
        dto.setLastName(e.getLastName());
        dto.setPhone(e.getPhone());
        return dto;
    }

    private AddressDto toAddressDto(AddressEntity e) {
        AddressDto dto = new AddressDto();
        dto.setId(e.getId());
        dto.setCustomerId(e.getCustomerId());
        dto.setType(e.getType());
        dto.setLine1(e.getLine1());
        dto.setLine2(e.getLine2());
        dto.setCity(e.getCity());
        dto.setState(e.getState());
        dto.setPincode(e.getPincode());
        dto.setIsDefault(e.getIsDefault());
        return dto;
    }

    @lombok.Data
    public static class CustomerDto {
        private UUID id;
        private UUID authId;
        private String firstName;
        private String lastName;
        private String phone;
    }

    @lombok.Data
    public static class AddressDto {
        private UUID id;
        private UUID customerId;
        private String type;
        private String line1;
        private String line2;
        private String city;
        private String state;
        private String pincode;
        private Boolean isDefault;
    }

    @lombok.Data
    public static class CreateCustomerCommand {
        private String firstName;
        private String lastName;
        private String phone;
    }

    @lombok.Data
    public static class UpdateCustomerCommand {
        private String firstName;
        private String lastName;
        private String phone;
    }

    @lombok.Data
    public static class CreateAddressCommand {
        private String type;
        private String line1;
        private String line2;
        private String city;
        private String state;
        private String pincode;
        private Boolean isDefault;
    }
}
