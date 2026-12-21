package com.portfolio.engine.compliance;

import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Holding;
import com.portfolio.engine.model.Product;
import com.portfolio.engine.model.RiskProfile;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.TradeSide;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ConcentrationRuleTest {

    private final ConcentrationRule rule = new ConcentrationRule();

    private final Client client = new Client("Test Client", RiskProfile.GROWTH);
    private final Product equity = product("EQ", AssetClass.EQUITY);
    private final Product bond = product("FI", AssetClass.FIXED_INCOME);
    private final Product cash = product("CSH", AssetClass.CASH);

    // $1000 portfolio: EQ $300 (30%), FI $600, CSH $100. All prices are $10.
    private final ComplianceContext context = new ComplianceContext(client, List.of(
            new Holding(client, equity, new BigDecimal("30")),
            new Holding(client, bond, new BigDecimal("60")),
            new Holding(client, cash, new BigDecimal("10"))));

    @Test
    void buyPushingProductAboveFortyPercentIsAViolation() {
        // EQ $300 + $150 = $450 of an unchanged $1000 total = 45%
        Optional<Violation> result = rule.check(buy(equity, "15"), context);

        assertThat(result).isPresent();
        assertThat(result.get().ruleName()).isEqualTo("CONCENTRATION");
        assertThat(result.get().message())
                .isEqualTo("Product EQ would be 45.00% of the portfolio after this trade, exceeding max 40%.");
    }

    @Test
    void buyLandingAtExactlyFortyPercentIsAllowed() {
        // EQ $300 + $100 = $400 of $1000 = exactly 40%
        assertThat(rule.check(buy(equity, "10"), context)).isEmpty();
    }

    @Test
    void buyingAProductNotYetHeldCountsOnlyTheTrade() {
        Product newProduct = product("NEW", AssetClass.EQUITY);

        assertThat(rule.check(buy(newProduct, "40"), context)).isEmpty();      // $400 = 40%
        assertThat(rule.check(buy(newProduct, "40.01"), context)).isPresent(); // $400.10 > 40%
    }

    @Test
    void sellingIsNeverAViolationEvenWhenAlreadyOverTheLimit() {
        // FI is already 60% of the portfolio, but selling only reduces that
        assertThat(rule.check(ProposedTrade.of(bond, TradeSide.SELL, new BigDecimal("5")), context)).isEmpty();
    }

    private static ProposedTrade buy(Product product, String quantity) {
        return ProposedTrade.of(product, TradeSide.BUY, new BigDecimal(quantity));
    }

    private static Product product(String ticker, AssetClass assetClass) {
        return new Product(ticker, ticker + " fund", assetClass, 1, new BigDecimal("10"));
    }
}
