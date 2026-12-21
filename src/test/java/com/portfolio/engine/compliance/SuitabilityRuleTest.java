package com.portfolio.engine.compliance;

import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Product;
import com.portfolio.engine.model.RiskProfile;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.TradeSide;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class SuitabilityRuleTest {

    private final SuitabilityRule rule = new SuitabilityRule();

    // CONSERVATIVE clients may hold products up to risk 2
    private final ComplianceContext conservative =
            new ComplianceContext(new Client("Test Client", RiskProfile.CONSERVATIVE), List.of());

    @Test
    void buyingAboveMaxRiskIsAViolation() {
        Optional<Violation> result = rule.check(trade(TradeSide.BUY, 4), conservative);

        assertThat(result).isPresent();
        assertThat(result.get().ruleName()).isEqualTo("SUITABILITY");
        assertThat(result.get().message()).isEqualTo("Product risk 4 exceeds max 2 for CONSERVATIVE client.");
    }

    @Test
    void buyingAtExactlyMaxRiskIsAllowed() {
        assertThat(rule.check(trade(TradeSide.BUY, 2), conservative)).isEmpty();
    }

    @Test
    void sellingIsNeverAViolationEvenForTheRiskiestProduct() {
        assertThat(rule.check(trade(TradeSide.SELL, 5), conservative)).isEmpty();
    }

    private static ProposedTrade trade(TradeSide side, int productRisk) {
        Product product = new Product("TEST", "Test fund", AssetClass.EQUITY, productRisk, new BigDecimal("10"));
        return ProposedTrade.of(product, side, new BigDecimal("5"));
    }
}
