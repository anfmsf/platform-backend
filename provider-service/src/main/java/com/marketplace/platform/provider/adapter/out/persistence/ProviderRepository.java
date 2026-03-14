package com.marketplace.platform.provider.adapter.out.persistence;

import com.marketplace.platform.provider.adapter.out.persistence.entity.ProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProviderRepository extends JpaRepository<ProviderEntity, UUID> {

    Optional<ProviderEntity> findByAuthId(UUID authId);
}
