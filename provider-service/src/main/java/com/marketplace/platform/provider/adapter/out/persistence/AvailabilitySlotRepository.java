package com.marketplace.platform.provider.adapter.out.persistence;

import com.marketplace.platform.provider.adapter.out.persistence.entity.AvailabilitySlotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlotEntity, UUID> {

    List<AvailabilitySlotEntity> findByProviderIdOrderByDayOfWeekAscStartTimeAsc(UUID providerId);

    void deleteByProviderId(UUID providerId);
}
