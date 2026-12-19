package com.portfolio.engine.dto;

import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Holding;
import com.portfolio.engine.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record HoldingResponse(
        Long id,
        String ticker,
        String productName,
        AssetClass assetClass,
        BigDecimal quantity,
        BigDecimal currentPrice,
        BigDecimal marketValue
) {

    public static HoldingResponse from(Holding holding) {
        Product product = holding.getProduct();
        return new HoldingResponse(
                holding.getId(),
                product.getTicker(),
                product.getName(),
                product.getAssetClass(),
                holding.getQuantity(),
                product.getCurrentPrice(),
                holding.marketValue().setScale(2, RoundingMode.HALF_UP));
    }
}
