package com.portfolio.engine.model;

import com.portfolio.engine.compliance.ComplianceStatus;
import com.portfolio.engine.rebalancing.TradeSide;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PrePersist;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * A permanent record of one trade the rebalancer proposed during an execution, whether it was
 * executed (APPROVED) or blocked (FLAGGED).
 *
 * Append-only: no setters, every column is non-updatable, Hibernate's {@code @Immutable} ignores
 * any attempted update, and {@code AuditEntryRepository} exposes no update or delete methods.
 */
@Entity
@Immutable
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", updatable = false)
    private Client client;

    // Stored as text, not a link to Product, so the record stays the same even if the catalogue changes
    @Column(nullable = false, updatable = false)
    private String ticker;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TradeSide side;

    @Column(nullable = false, updatable = false, precision = 19, scale = 4)
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ComplianceStatus status;

    @ElementCollection
    @CollectionTable(name = "audit_entry_violation", joinColumns = @JoinColumn(name = "audit_entry_id"))
    @OrderColumn(name = "position")
    private List<AuditViolation> violations = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected AuditEntry() {
        // required by JPA
    }

    public AuditEntry(Client client, String ticker, TradeSide side, BigDecimal quantity,
                      ComplianceStatus status, List<AuditViolation> violations) {
        this.client = client;
        this.ticker = ticker;
        this.side = side;
        this.quantity = quantity;
        this.status = status;
        this.violations = new ArrayList<>(violations);
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public String getTicker() {
        return ticker;
    }

    public TradeSide getSide() {
        return side;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public ComplianceStatus getStatus() {
        return status;
    }

    public List<AuditViolation> getViolations() {
        return List.copyOf(violations);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
