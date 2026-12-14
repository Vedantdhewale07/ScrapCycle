package com.scrapcycle.repository;

import com.scrapcycle.model.PickupRequest;
import com.scrapcycle.model.PickupStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PickupRepository extends JpaRepository<PickupRequest, Long> {
    List<PickupRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<PickupRequest> findByCollectorIdOrderByCreatedAtDesc(Long collectorId);
    List<PickupRequest> findByStatusOrderByCreatedAtDesc(PickupStatus status);
    List<PickupRequest> findAllByOrderByCreatedAtDesc();
    long countByStatus(PickupStatus status);
}
