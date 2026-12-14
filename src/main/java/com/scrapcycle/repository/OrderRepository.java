package com.scrapcycle.repository;

import com.scrapcycle.model.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByRecyclerIdOrderByCreatedAtDesc(Long recyclerId);
    List<PurchaseOrder> findAllByOrderByCreatedAtDesc();
}
