package com.portfolio.engine.controller;

import com.portfolio.engine.dto.AllocationResponse;
import com.portfolio.engine.service.AllocationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints that analyse a client's whole portfolio (allocation now, rebalancing in milestone 5). */
@RestController
@RequestMapping("/api/clients/{clientId}")
public class PortfolioController {

    private final AllocationService allocationService;

    public PortfolioController(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @GetMapping("/allocation")
    public AllocationResponse allocation(@PathVariable Long clientId) {
        return allocationService.getAllocation(clientId);
    }
}
