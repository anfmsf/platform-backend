package com.marketplace.platform.provider.adapter.out.persistence;

import com.marketplace.platform.provider.adapter.out.persistence.entity.ProviderServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface ProviderServiceRepository extends JpaRepository<ProviderServiceEntity, UUID> {

    List<ProviderServiceEntity> findByProviderId(UUID providerId);

    List<ProviderServiceEntity> findByProviderIdIn(Collection<UUID> providerIds);

    void deleteByProviderId(UUID providerId);

    @Query("SELECT DISTINCT ps.providerId FROM ProviderServiceEntity ps WHERE ps.categoryId = :categoryId")
    List<UUID> findDistinctProviderIdsByCategoryId(@Param("categoryId") UUID categoryId);
}
