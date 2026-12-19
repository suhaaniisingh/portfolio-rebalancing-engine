package com.portfolio.engine.model;

import java.math.BigDecimal;

/**
 * Simplified model: each risk profile sets a target asset mix (in percent) and the
 * highest product risk rating the client may buy. This enum is the only place these
 * numbers are defined.
 */
public enum RiskProfile {

    //           equity  fixedIncome  cash  maxRiskRating
    CONSERVATIVE(30,     60,          10,   2),
    BALANCED    (60,     35,          5,    3),
    GROWTH      (85,     15,          0,    4);

    private final BigDecimal equityTarget;
    private final BigDecimal fixedIncomeTarget;
    private final BigDecimal cashTarget;
    private final int maxRiskRating;

    RiskProfile(int equityTarget, int fixedIncomeTarget, int cashTarget, int maxRiskRating) {
        this.equityTarget = BigDecimal.valueOf(equityTarget);
        this.fixedIncomeTarget = BigDecimal.valueOf(fixedIncomeTarget);
        this.cashTarget = BigDecimal.valueOf(cashTarget);
        this.maxRiskRating = maxRiskRating;
    }

    /** Target weight for an asset class, as a percentage (e.g. 30 means 30%). */
    public BigDecimal targetPercentFor(AssetClass assetClass) {
        return switch (assetClass) {
            case EQUITY -> equityTarget;
            case FIXED_INCOME -> fixedIncomeTarget;
            case CASH -> cashTarget;
        };
    }

    public int getMaxRiskRating() {
        return maxRiskRating;
    }
}
