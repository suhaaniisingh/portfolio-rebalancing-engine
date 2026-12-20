package com.portfolio.engine.compliance;

import com.portfolio.engine.rebalancing.ProposedTrade;

import java.util.List;

/** A proposed trade together with its compliance verdict. */
public record ComplianceResult(ProposedTrade trade, ComplianceStatus status, List<Violation> violations) {

    /** APPROVED if there are no violations, otherwise FLAGGED. */
    public static ComplianceResult of(ProposedTrade trade, List<Violation> violations) {
        ComplianceStatus status = violations.isEmpty() ? ComplianceStatus.APPROVED : ComplianceStatus.FLAGGED;
        return new ComplianceResult(trade, status, List.copyOf(violations));
    }
}
