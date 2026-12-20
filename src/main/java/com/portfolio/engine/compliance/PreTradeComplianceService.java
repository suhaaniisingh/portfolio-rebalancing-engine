package com.portfolio.engine.compliance;

import com.portfolio.engine.rebalancing.ProposedTrade;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Runs every compliance rule against every proposed trade. It knows nothing about any specific
 * rule: Spring injects all {@link ComplianceRule} beans as a list, so adding a rule never
 * changes this class.
 */
@Service
public class PreTradeComplianceService {

    private final List<ComplianceRule> rules;

    public PreTradeComplianceService(List<ComplianceRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public ComplianceResult check(ProposedTrade trade, ComplianceContext context) {
        // Every rule runs, even after one fails, so the advisor sees all problems at once
        List<Violation> violations = rules.stream()
                .map(rule -> rule.check(trade, context))
                .flatMap(Optional::stream)
                .toList();
        return ComplianceResult.of(trade, violations);
    }

    public List<ComplianceResult> checkAll(List<ProposedTrade> trades, ComplianceContext context) {
        return trades.stream().map(trade -> check(trade, context)).toList();
    }
}
