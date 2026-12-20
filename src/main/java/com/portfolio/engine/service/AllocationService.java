package com.portfolio.engine.service;

import com.portfolio.engine.dto.AllocationResponse;
import com.portfolio.engine.dto.AssetClassAllocation;
import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.PortfolioValuation;
import com.portfolio.engine.model.RiskProfile;
import com.portfolio.engine.repository.HoldingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

@Service
public class AllocationService {

    private final ClientService clientService;
    private final HoldingRepository holdingRepository;

    public AllocationService(ClientService clientService, HoldingRepository holdingRepository) {
        this.clientService = clientService;
        this.holdingRepository = holdingRepository;
    }

    @Transactional(readOnly = true)
    public AllocationResponse getAllocation(Long clientId) {
        Client client = clientService.getClient(clientId);
        PortfolioValuation valuation = PortfolioValuation.of(holdingRepository.findByClientId(clientId));
        RiskProfile profile = client.getRiskProfile();

        List<AssetClassAllocation> rows = Arrays.stream(AssetClass.values())
                .map(assetClass -> {
                    BigDecimal current = valuation.percentOf(assetClass);
                    BigDecimal target = profile.targetPercentFor(assetClass);
                    return new AssetClassAllocation(
                            assetClass,
                            money(valuation.valueOf(assetClass)),
                            percent(current),
                            percent(target),
                            percent(current.subtract(target)));
                })
                .toList();

        return new AllocationResponse(client.getId(), profile, money(valuation.getTotalValue()), rows);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal percent(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
