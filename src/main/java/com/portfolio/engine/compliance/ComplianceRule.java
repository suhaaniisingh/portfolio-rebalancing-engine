package com.portfolio.engine.compliance;

import com.portfolio.engine.rebalancing.ProposedTrade;

import java.util.Optional;

/**
 * One pre-trade compliance rule (strategy pattern). To add a rule, write a new
 * {@code @Component} class that implements this interface. {@link PreTradeComplianceService}
 * picks it up automatically, and nothing else changes.
 */
public interface ComplianceRule {

    String name();

    /** @return a violation if the trade breaks this rule, or empty if it's fine */
    Optional<Violation> check(ProposedTrade trade, ComplianceContext context);
}
