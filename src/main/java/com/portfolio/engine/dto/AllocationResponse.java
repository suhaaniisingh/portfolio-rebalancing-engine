package com.portfolio.engine.dto;

import com.portfolio.engine.model.RiskProfile;

import java.math.BigDecimal;
import java.util.List;

public record AllocationResponse(
        Long clientId,
        RiskProfile riskProfile,
        BigDecimal totalValue,
        List<AssetClassAllocation> allocations
) {
}
