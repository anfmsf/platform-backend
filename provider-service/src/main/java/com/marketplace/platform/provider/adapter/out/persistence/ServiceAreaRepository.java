package com.marketplace.platform.provider.adapter.out.persistence;

import com.marketplace.platform.provider.adapter.out.persistence.entity.ServiceAreaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface ServiceAreaRepository extends JpaRepository<ServiceAreaEntity, UUID> {

    List<ServiceAreaEntity> findByProviderId(UUID providerId);

    List<ServiceAreaEntity> findByProviderIdIn(Collection<UUID> providerIds);

    void deleteByProviderId(UUID providerId);

    @Query("SELECT DISTINCT sa.providerId FROM ServiceAreaEntity sa WHERE sa.pincode = :pincode")
    List<UUID> findDistinctProviderIdsByPincode(@Param("pincode") String pincode);
}
