package com.portfolio.engine.controller;

import com.portfolio.engine.dto.AllocationResponse;
import com.portfolio.engine.dto.RebalancePreviewResponse;
import com.portfolio.engine.service.AllocationService;
import com.portfolio.engine.service.RebalancingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints that analyse a client's whole portfolio. */
@RestController
@RequestMapping("/api/clients/{clientId}")
public class PortfolioController {

    private final AllocationService allocationService;
    private final RebalancingService rebalancingService;

    public PortfolioController(AllocationService allocationService, RebalancingService rebalancingService) {
        this.allocationService = allocationService;
        this.rebalancingService = rebalancingService;
    }

    @GetMapping("/allocation")
    public AllocationResponse allocation(@PathVariable Long clientId) {
        return allocationService.getAllocation(clientId);
    }

    @PostMapping("/rebalance/preview")
    public RebalancePreviewResponse previewRebalance(@PathVariable Long clientId) {
        return rebalancingService.preview(clientId);
    }
}
