package com.portfolio.engine.dto;

import com.portfolio.engine.compliance.ComplianceResult;
import com.portfolio.engine.compliance.ComplianceStatus;
import com.portfolio.engine.compliance.Violation;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.TradeSide;

import java.math.BigDecimal;
import java.util.List;

public record TradePreview(
        String ticker,
        TradeSide side,
        BigDecimal quantity,
        BigDecimal amount,
        ComplianceStatus status,
        List<Violation> violations
) {

    public static TradePreview from(ComplianceResult result) {
        ProposedTrade trade = result.trade();
        return new TradePreview(
                trade.product().getTicker(),
                trade.side(),
                trade.quantity(),
                trade.amount(),
                result.status(),
                result.violations());
    }
}
