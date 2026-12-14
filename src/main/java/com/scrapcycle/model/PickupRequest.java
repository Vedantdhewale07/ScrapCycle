package com.scrapcycle.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pickup_requests")
public class PickupRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) private AppUser customer;
    @ManyToOne private AppUser collector;
    @ManyToOne(optional = false) private ScrapCategory category;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal quantityKg;
    @Column(nullable = false, length = 500) private String address;
    @Column(nullable = false) private LocalDate preferredDate;
    @Column(length = 500) private String notes;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private PickupStatus status = PickupStatus.REQUESTED;
    private LocalDateTime createdAt = LocalDateTime.now();

    public PickupRequest() {}
    public PickupRequest(AppUser customer, ScrapCategory category, BigDecimal quantityKg,
                         String address, LocalDate preferredDate, String notes) {
        this.customer = customer; this.category = category; this.quantityKg = quantityKg;
        this.address = address; this.preferredDate = preferredDate; this.notes = notes;
        this.status = PickupStatus.REQUESTED; this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public AppUser getCustomer() { return customer; }
    public AppUser getCollector() { return collector; }
    public ScrapCategory getCategory() { return category; }
    public BigDecimal getQuantityKg() { return quantityKg; }
    public String getAddress() { return address; }
    public LocalDate getPreferredDate() { return preferredDate; }
    public String getNotes() { return notes; }
    public PickupStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCollector(AppUser collector) { this.collector = collector; }
    public void setStatus(PickupStatus status) { this.status = status; }
}
