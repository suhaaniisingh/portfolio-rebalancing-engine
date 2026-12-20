package com.portfolio.engine.service;

import com.portfolio.engine.compliance.ComplianceContext;
import com.portfolio.engine.compliance.ComplianceResult;
import com.portfolio.engine.compliance.PreTradeComplianceService;
import com.portfolio.engine.dto.RebalancePreviewResponse;
import com.portfolio.engine.dto.TradePreview;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Holding;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.RebalancingEngine;
import com.portfolio.engine.repository.HoldingRepository;
import com.portfolio.engine.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Connects the two parts: the engine proposes trades, then the compliance service checks them.
 * This is the only class that knows about both. They never call each other.
 */
@Service
public class RebalancingService {

    private final ClientService clientService;
    private final HoldingRepository holdingRepository;
    private final ProductRepository productRepository;
    private final RebalancingEngine rebalancingEngine;
    private final PreTradeComplianceService complianceService;

    public RebalancingService(ClientService clientService,
                              HoldingRepository holdingRepository,
                              ProductRepository productRepository,
                              RebalancingEngine rebalancingEngine,
                              PreTradeComplianceService complianceService) {
        this.clientService = clientService;
        this.holdingRepository = holdingRepository;
        this.productRepository = productRepository;
        this.rebalancingEngine = rebalancingEngine;
        this.complianceService = complianceService;
    }

    /** Read-only: shows what would happen, but changes no holdings. */
    @Transactional(readOnly = true)
    public RebalancePreviewResponse preview(Long clientId) {
        Client client = clientService.getClient(clientId);
        List<Holding> holdings = holdingRepository.findByClientId(clientId);

        List<ProposedTrade> trades = rebalancingEngine.propose(client, holdings, productRepository.findAll());
        List<ComplianceResult> results = complianceService.checkAll(trades, new ComplianceContext(client, holdings));

        return new RebalancePreviewResponse(
                client.getId(),
                client.getRiskProfile(),
                results.stream().map(TradePreview::from).toList());
    }
}
