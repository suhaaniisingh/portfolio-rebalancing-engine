package com.portfolio.engine.dto;

import com.portfolio.engine.model.RiskProfile;

import java.util.List;

/** APPROVED trades in the list were applied to holdings; FLAGGED ones were not. All were audited. */
public record RebalanceExecutionResponse(
        Long clientId,
        RiskProfile riskProfile,
        int executedCount,
        int flaggedCount,
        List<TradePreview> trades
) {
}
