package com.scrapcycle.model;

import jakarta.persistence.*;

@Entity
@Table(name = "scrap_categories")
public class ScrapCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String name;
    @Column(length = 300)
    private String description;
    private boolean active = true;

    public ScrapCategory() {}
    public ScrapCategory(String name, String description) {
        this.name = name; this.description = description; this.active = true;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }
}
