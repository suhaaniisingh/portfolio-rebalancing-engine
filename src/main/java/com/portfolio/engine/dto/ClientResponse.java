package com.portfolio.engine.dto;

import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.RiskProfile;

import java.time.Instant;

public record ClientResponse(Long id, String name, RiskProfile riskProfile, Instant createdAt) {

    public static ClientResponse from(Client client) {
        return new ClientResponse(client.getId(), client.getName(), client.getRiskProfile(), client.getCreatedAt());
    }
}
