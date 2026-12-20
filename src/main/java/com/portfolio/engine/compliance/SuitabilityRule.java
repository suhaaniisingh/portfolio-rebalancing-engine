package com.portfolio.engine.compliance;

import com.portfolio.engine.model.RiskProfile;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.TradeSide;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * A client may not buy a product riskier than their risk profile allows.
 * Selling is always allowed, because it lowers the client's exposure.
 */
@Component
public class SuitabilityRule implements ComplianceRule {

    @Override
    public String name() {
        return "SUITABILITY";
    }

    @Override
    public Optional<Violation> check(ProposedTrade trade, ComplianceContext context) {
        if (trade.side() == TradeSide.SELL) {
            return Optional.empty();
        }

        RiskProfile profile = context.client().getRiskProfile();
        int productRisk = trade.product().getRiskRating();
        int maxRisk = profile.getMaxRiskRating();

        if (productRisk > maxRisk) {
            return Optional.of(new Violation(name(),
                    "Product risk " + productRisk + " exceeds max " + maxRisk + " for " + profile + " client."));
        }
        return Optional.empty();
    }
}
