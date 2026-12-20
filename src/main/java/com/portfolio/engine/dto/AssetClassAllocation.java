package com.portfolio.engine.dto;

import com.portfolio.engine.model.AssetClass;

import java.math.BigDecimal;

/**
 * One row of the allocation report. Drift = current% - target%:
 * positive means overweight, negative means underweight.
 */
public record AssetClassAllocation(
        AssetClass assetClass,
        BigDecimal currentValue,
        BigDecimal currentPercent,
        BigDecimal targetPercent,
        BigDecimal drift
) {
}
