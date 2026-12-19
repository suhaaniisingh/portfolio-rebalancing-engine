package com.portfolio.engine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;

import java.time.Instant;

@Entity
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // Stored as text ("BALANCED") rather than a number, so adding or reordering
    // enum values never silently changes existing rows
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskProfile riskProfile;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Client() {
        // required by JPA
    }

    public Client(String name, RiskProfile riskProfile) {
        this.name = name;
        this.riskProfile = riskProfile;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public RiskProfile getRiskProfile() {
        return riskProfile;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
