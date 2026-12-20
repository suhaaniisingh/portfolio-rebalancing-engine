package com.portfolio.engine.dto;

import com.portfolio.engine.model.RiskProfile;

import java.util.List;

/** An empty trades list means the portfolio is already within tolerance of its target. */
public record RebalancePreviewResponse(Long clientId, RiskProfile riskProfile, List<TradePreview> trades) {
}
