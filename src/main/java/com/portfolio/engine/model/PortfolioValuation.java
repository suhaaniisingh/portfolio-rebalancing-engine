package com.portfolio.engine.model;

import com.portfolio.engine.exception.EmptyPortfolioException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A snapshot of a portfolio's value: the total, and how much sits in each asset class.
 * Shared by the allocation endpoint and the rebalancing engine so both do the maths the same way.
 */
public final class PortfolioValuation {

    /** Percentages keep 4 decimal places internally; responses round them for display. */
    private static final int PERCENT_SCALE = 4;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal totalValue;
    private final Map<AssetClass, BigDecimal> valueByAssetClass;

    private PortfolioValuation(BigDecimal totalValue, Map<AssetClass, BigDecimal> valueByAssetClass) {
        this.totalValue = totalValue;
        this.valueByAssetClass = valueByAssetClass;
    }

    public static PortfolioValuation of(List<Holding> holdings) {
        if (holdings.isEmpty()) {
            throw new EmptyPortfolioException();
        }

        // Start every class at zero so a class the client doesn't hold still shows up as 0%
        Map<AssetClass, BigDecimal> byClass = new EnumMap<>(AssetClass.class);
        for (AssetClass assetClass : AssetClass.values()) {
            byClass.put(assetClass, BigDecimal.ZERO);
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Holding holding : holdings) {
            BigDecimal value = holding.marketValue();
            byClass.merge(holding.getProduct().getAssetClass(), value, BigDecimal::add);
            total = total.add(value);
        }

        return new PortfolioValuation(total, Collections.unmodifiableMap(byClass));
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public BigDecimal valueOf(AssetClass assetClass) {
        return valueByAssetClass.get(assetClass);
    }

    /** Share of the portfolio in this asset class, as a percentage (e.g. 9.6994 means 9.6994%). */
    public BigDecimal percentOf(AssetClass assetClass) {
        return valueOf(assetClass).multiply(HUNDRED).divide(totalValue, PERCENT_SCALE, RoundingMode.HALF_UP);
    }
}
