package com.marketplace.platform.user.adapter.out.persistence;

import com.marketplace.platform.user.adapter.out.persistence.entity.AddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AddressRepository extends JpaRepository<AddressEntity, UUID> {

    List<AddressEntity> findByCustomerIdOrderByIsDefaultDesc(UUID customerId);
}
