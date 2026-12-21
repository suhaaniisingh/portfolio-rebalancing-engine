package com.portfolio.engine.dto;

import com.portfolio.engine.compliance.ComplianceStatus;
import com.portfolio.engine.compliance.Violation;
import com.portfolio.engine.model.AuditEntry;
import com.portfolio.engine.rebalancing.TradeSide;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record AuditEntryResponse(
        Long id,
        String ticker,
        TradeSide side,
        BigDecimal quantity,
        ComplianceStatus status,
        List<Violation> violations,
        Instant createdAt
) {

    public static AuditEntryResponse from(AuditEntry entry) {
        return new AuditEntryResponse(
                entry.getId(),
                entry.getTicker(),
                entry.getSide(),
                entry.getQuantity(),
                entry.getStatus(),
                entry.getViolations().stream()
                        .map(v -> new Violation(v.getRuleName(), v.getMessage()))
                        .toList(),
                entry.getCreatedAt());
    }
}
