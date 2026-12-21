package com.portfolio.engine.controller;

import com.portfolio.engine.dto.AllocationResponse;
import com.portfolio.engine.dto.AuditEntryResponse;
import com.portfolio.engine.dto.RebalanceExecutionResponse;
import com.portfolio.engine.dto.RebalancePreviewResponse;
import com.portfolio.engine.service.AllocationService;
import com.portfolio.engine.service.AuditService;
import com.portfolio.engine.service.RebalancingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints that analyse or act on a client's whole portfolio. */
@RestController
@RequestMapping("/api/clients/{clientId}")
public class PortfolioController {

    private final AllocationService allocationService;
    private final RebalancingService rebalancingService;
    private final AuditService auditService;

    public PortfolioController(AllocationService allocationService,
                               RebalancingService rebalancingService,
                               AuditService auditService) {
        this.allocationService = allocationService;
        this.rebalancingService = rebalancingService;
        this.auditService = auditService;
    }

    @GetMapping("/allocation")
    public AllocationResponse allocation(@PathVariable Long clientId) {
        return allocationService.getAllocation(clientId);
    }

    @PostMapping("/rebalance/preview")
    public RebalancePreviewResponse previewRebalance(@PathVariable Long clientId) {
        return rebalancingService.preview(clientId);
    }

    @PostMapping("/rebalance/execute")
    public RebalanceExecutionResponse executeRebalance(@PathVariable Long clientId) {
        return rebalancingService.execute(clientId);
    }

    @GetMapping("/audit-log")
    public List<AuditEntryResponse> auditLog(@PathVariable Long clientId) {
        return auditService.getAuditLog(clientId);
    }
}
