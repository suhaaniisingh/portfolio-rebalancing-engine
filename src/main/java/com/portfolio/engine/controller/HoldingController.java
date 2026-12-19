package com.portfolio.engine.controller;

import com.portfolio.engine.dto.AddHoldingRequest;
import com.portfolio.engine.dto.HoldingResponse;
import com.portfolio.engine.service.HoldingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clients/{clientId}/holdings")
public class HoldingController {

    private final HoldingService holdingService;

    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HoldingResponse add(@PathVariable Long clientId, @Valid @RequestBody AddHoldingRequest request) {
        return holdingService.addHolding(clientId, request);
    }

    @GetMapping
    public List<HoldingResponse> findAll(@PathVariable Long clientId) {
        return holdingService.getHoldings(clientId);
    }

    @DeleteMapping("/{holdingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long clientId, @PathVariable Long holdingId) {
        holdingService.deleteHolding(clientId, holdingId);
    }
}
