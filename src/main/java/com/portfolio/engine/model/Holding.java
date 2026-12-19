package com.portfolio.engine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

/** A client's position in one product. Each client has at most one holding per product. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"client_id", "product_id"}))
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    /** Fractional units allowed (like fractional shares), up to 4 decimal places. */
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;

    protected Holding() {
        // required by JPA
    }

    public Holding(Client client, Product product, BigDecimal quantity) {
        this.client = client;
        this.product = product;
        this.quantity = quantity;
    }

    /** Market value of this position: quantity x current price. */
    public BigDecimal marketValue() {
        return quantity.multiply(product.getCurrentPrice());
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
}
