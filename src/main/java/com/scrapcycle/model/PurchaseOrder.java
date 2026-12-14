package com.scrapcycle.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) private AppUser recycler;
    @ManyToOne(optional = false) private PickupRequest pickup;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal quantityKg;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal offeredPrice;
    @Column(nullable = false, length = 20) private String status = "PLACED";
    private LocalDateTime createdAt = LocalDateTime.now();

    public PurchaseOrder() {}
    public PurchaseOrder(AppUser recycler, PickupRequest pickup, BigDecimal quantityKg, BigDecimal offeredPrice) {
        this.recycler = recycler; this.pickup = pickup; this.quantityKg = quantityKg;
        this.offeredPrice = offeredPrice; this.status = "PLACED"; this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public AppUser getRecycler() { return recycler; }
    public PickupRequest getPickup() { return pickup; }
    public BigDecimal getQuantityKg() { return quantityKg; }
    public BigDecimal getOfferedPrice() { return offeredPrice; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(String status) { this.status = status; }
}
