package com.portfolio.engine.service;

import com.portfolio.engine.compliance.ComplianceContext;
import com.portfolio.engine.compliance.ComplianceResult;
import com.portfolio.engine.compliance.ComplianceStatus;
import com.portfolio.engine.compliance.PreTradeComplianceService;
import com.portfolio.engine.dto.RebalanceExecutionResponse;
import com.portfolio.engine.dto.RebalancePreviewResponse;
import com.portfolio.engine.dto.TradePreview;
import com.portfolio.engine.model.AuditEntry;
import com.portfolio.engine.model.AuditViolation;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Holding;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.RebalancingEngine;
import com.portfolio.engine.rebalancing.TradeSide;
import com.portfolio.engine.repository.AuditEntryRepository;
import com.portfolio.engine.repository.HoldingRepository;
import com.portfolio.engine.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Connects the two parts: the engine proposes trades, then the compliance service checks them.
 * This is the only class that knows about both. They never call each other.
 */
@Service
public class RebalancingService {

    private final ClientService clientService;
    private final HoldingRepository holdingRepository;
    private final ProductRepository productRepository;
    private final AuditEntryRepository auditEntryRepository;
    private final RebalancingEngine rebalancingEngine;
    private final PreTradeComplianceService complianceService;

    public RebalancingService(ClientService clientService,
                              HoldingRepository holdingRepository,
                              ProductRepository productRepository,
                              AuditEntryRepository auditEntryRepository,
                              RebalancingEngine rebalancingEngine,
                              PreTradeComplianceService complianceService) {
        this.clientService = clientService;
        this.holdingRepository = holdingRepository;
        this.productRepository = productRepository;
        this.auditEntryRepository = auditEntryRepository;
        this.rebalancingEngine = rebalancingEngine;
        this.complianceService = complianceService;
    }

    /** Read-only: shows what would happen, but changes no holdings. */
    @Transactional(readOnly = true)
    public RebalancePreviewResponse preview(Long clientId) {
        Evaluation evaluation = evaluate(clientId);
        return new RebalancePreviewResponse(
                clientId,
                evaluation.client().getRiskProfile(),
                evaluation.results().stream().map(TradePreview::from).toList());
    }

    /**
     * Applies only the APPROVED trades to holdings and writes every trade, approved or flagged,
     * to the audit log. One transaction: if anything fails part-way, no holding changes and no
     * audit entries are kept.
     */
    @Transactional
    public RebalanceExecutionResponse execute(Long clientId) {
        Evaluation evaluation = evaluate(clientId);

        int executed = 0;
        for (ComplianceResult result : evaluation.results()) {
            if (result.status() == ComplianceStatus.APPROVED) {
                apply(result.trade(), evaluation.client(), evaluation.holdings());
                executed++;
            }
            auditEntryRepository.save(toAuditEntry(evaluation.client(), result));
        }

        return new RebalanceExecutionResponse(
                clientId,
                evaluation.client().getRiskProfile(),
                executed,
                evaluation.results().size() - executed,
                evaluation.results().stream().map(TradePreview::from).toList());
    }

    /** Shared by preview and execute, so executing always does exactly what a preview would show. */
    private Evaluation evaluate(Long clientId) {
        Client client = clientService.getClient(clientId);
        List<Holding> holdings = holdingRepository.findByClientId(clientId);

        List<ProposedTrade> trades = rebalancingEngine.propose(client, holdings, productRepository.findAll());
        List<ComplianceResult> results = complianceService.checkAll(trades, new ComplianceContext(client, holdings));
        return new Evaluation(client, holdings, results);
    }

    /**
     * Changes to existing holdings are saved automatically when the transaction commits
     * (Hibernate dirty checking). Only new and removed holdings need explicit repository calls.
     */
    private void apply(ProposedTrade trade, Client client, List<Holding> holdings) {
        String ticker = trade.product().getTicker();
        Optional<Holding> existing = holdings.stream()
                .filter(holding -> holding.getProduct().getTicker().equals(ticker))
                .findFirst();

        if (trade.side() == TradeSide.BUY) {
            existing.ifPresentOrElse(
                    holding -> holding.setQuantity(holding.getQuantity().add(trade.quantity())),
                    () -> holdingRepository.save(new Holding(client, trade.product(), trade.quantity())));
            return;
        }

        Holding holding = existing.orElseThrow(
                () -> new IllegalStateException("Cannot sell " + ticker + ": the client doesn't hold it"));
        BigDecimal remaining = holding.getQuantity().subtract(trade.quantity());
        if (remaining.signum() <= 0) {
            holdingRepository.delete(holding); // sold the whole position
        } else {
            holding.setQuantity(remaining);
        }
    }

    private static AuditEntry toAuditEntry(Client client, ComplianceResult result) {
        ProposedTrade trade = result.trade();
        List<AuditViolation> violations = result.violations().stream()
                .map(v -> new AuditViolation(v.ruleName(), v.message()))
                .toList();
        return new AuditEntry(client, trade.product().getTicker(), trade.side(), trade.quantity(),
                result.status(), violations);
    }

    private record Evaluation(Client client, List<Holding> holdings, List<ComplianceResult> results) {
    }
}
