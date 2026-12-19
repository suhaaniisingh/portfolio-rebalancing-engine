package com.portfolio.engine.dto;

import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String ticker,
        String name,
        AssetClass assetClass,
        int riskRating,
        BigDecimal currentPrice
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getTicker(),
                product.getName(),
                product.getAssetClass(),
                product.getRiskRating(),
                product.getCurrentPrice());
    }
}
