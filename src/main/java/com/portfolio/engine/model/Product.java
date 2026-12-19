package com.portfolio.engine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String ticker;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetClass assetClass;

    /** 1 (lowest risk) to 5 (highest risk). */
    @Column(nullable = false)
    private int riskRating;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal currentPrice;

    protected Product() {
        // required by JPA
    }

    public Product(String ticker, String name, AssetClass assetClass, int riskRating, BigDecimal currentPrice) {
        this.ticker = ticker;
        this.name = name;
        this.assetClass = assetClass;
        this.riskRating = riskRating;
        this.currentPrice = currentPrice;
    }

    public Long getId() {
        return id;
    }

    public String getTicker() {
        return ticker;
    }

    public String getName() {
        return name;
    }

    public AssetClass getAssetClass() {
        return assetClass;
    }

    public int getRiskRating() {
        return riskRating;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }
}
