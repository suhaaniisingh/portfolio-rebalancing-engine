package com.portfolio.engine.rebalancing;

import com.portfolio.engine.exception.EmptyPortfolioException;
import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Holding;
import com.portfolio.engine.model.Product;
import com.portfolio.engine.model.RiskProfile;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Plain unit tests: no Spring, no database. The engine is just called with objects built here. */
class RebalancingEngineTest {

    private final RebalancingEngine engine = new RebalancingEngine();

    // Simple prices so the expected numbers are easy to check by hand
    private final Product equityRisk2 = product("EQ2", AssetClass.EQUITY, 2, "10");
    private final Product equityRisk3 = product("EQ3", AssetClass.EQUITY, 3, "20");
    private final Product equityRisk4 = product("EQ4", AssetClass.EQUITY, 4, "10");
    private final Product bondRisk1 = product("FI1", AssetClass.FIXED_INCOME, 1, "10");
    private final Product bondRisk2 = product("FI2", AssetClass.FIXED_INCOME, 2, "10");
    private final Product cash = product("CSH", AssetClass.CASH, 1, "10");

    private final List<Product> catalogue = List.of(equityRisk2, equityRisk3, equityRisk4, bondRisk1, bondRisk2, cash);

    @Test
    void portfolioOnTargetProducesNoTrades() {
        Client client = client(RiskProfile.BALANCED); // 60 / 35 / 5
        List<Holding> holdings = List.of(
                holding(client, equityRisk2, "60"),  // $600 = 60%
                holding(client, bondRisk1, "35"),    // $350 = 35%
                holding(client, cash, "5"));         // $50  = 5%

        assertThat(engine.propose(client, holdings, catalogue)).isEmpty();
    }

    @Test
    void driftWithinFivePointsProducesNoTrades() {
        Client client = client(RiskProfile.BALANCED);
        List<Holding> holdings = List.of(
                holding(client, equityRisk2, "64"),  // 64% (+4)
                holding(client, bondRisk1, "32"),    // 32% (-3)
                holding(client, cash, "4"));         // 4%  (-1)

        assertThat(engine.propose(client, holdings, catalogue)).isEmpty();
    }

    @Test
    void driftOfExactlyFivePointsIsStillWithinTolerance() {
        Client client = client(RiskProfile.BALANCED);
        List<Holding> holdings = List.of(
                holding(client, equityRisk2, "65"),  // 65% (+5)
                holding(client, bondRisk1, "30"),    // 30% (-5)
                holding(client, cash, "5"));         // 5%  (0)

        assertThat(engine.propose(client, holdings, catalogue)).isEmpty();
    }

    @Test
    void overweightClassProducesSellsSplitProportionallyByValue() {
        Client client = client(RiskProfile.BALANCED);
        List<Holding> holdings = List.of(
                holding(client, equityRisk2, "40"),  // $400
                holding(client, equityRisk3, "20"),  // $400 -> equity $800 = 80%, target 60% -> sell $200
                holding(client, bondRisk1, "20"));   // $200 = 20%, target 35% -> buy $150

        List<ProposedTrade> sells = trades(engine.propose(client, holdings, catalogue), TradeSide.SELL);

        // Each equity holding is half the class's value, so each sells $100
        assertThat(sells).hasSize(2);
        assertTrade(sells.get(0), equityRisk2, "10", "100.00");  // 10 units x $10
        assertTrade(sells.get(1), equityRisk3, "5", "100.00");   // 5 units x $20
    }

    @Test
    void underweightClassBuysTheClientsLowestRiskHoldingInThatClass() {
        Client client = client(RiskProfile.GROWTH); // 85 / 15 / 0
        List<Holding> holdings = List.of(
                holding(client, equityRisk4, "30"),  // $300
                holding(client, equityRisk3, "10"),  // $200 -> equity 50%, target 85% -> buy $350
                holding(client, bondRisk1, "50"));   // $500 = 50%, target 15% -> sell $350

        List<ProposedTrade> buys = trades(engine.propose(client, holdings, catalogue), TradeSide.BUY);

        // EQ3 is the lowest-risk equity the client HOLDS. The catalogue's EQ2 (risk 2) is ignored.
        assertThat(buys).hasSize(1);
        assertTrade(buys.get(0), equityRisk3, "17.5", "350.00");  // $350 / $20
    }

    @Test
    void holdingNothingInUnderweightClassBuysLowestRiskCatalogueProduct() {
        Client client = client(RiskProfile.CONSERVATIVE); // 30 / 60 / 10
        List<Holding> holdings = List.of(holding(client, bondRisk2, "100")); // $1000, all fixed income

        List<ProposedTrade> trades = engine.propose(client, holdings, catalogue);
        List<ProposedTrade> buys = trades(trades, TradeSide.BUY);

        assertThat(buys).hasSize(2);
        assertTrade(buys.get(0), equityRisk2, "30", "300.00");  // lowest-risk equity in the catalogue
        assertTrade(buys.get(1), cash, "10", "100.00");
        assertTrade(trades(trades, TradeSide.SELL).get(0), bondRisk2, "40", "400.00");
    }

    @Test
    void sellsAreListedBeforeBuys() {
        Client client = client(RiskProfile.CONSERVATIVE);
        List<Holding> holdings = List.of(holding(client, bondRisk2, "100"));

        List<TradeSide> sides = engine.propose(client, holdings, catalogue).stream().map(ProposedTrade::side).toList();

        assertThat(sides).containsExactly(TradeSide.SELL, TradeSide.BUY, TradeSide.BUY);
    }

    @Test
    void quantityIsRoundedDownToFourDecimalPlaces() {
        Product equityPricedAt7 = product("EQ7", AssetClass.EQUITY, 2, "7");
        Client client = client(RiskProfile.CONSERVATIVE);
        List<Holding> holdings = List.of(holding(client, bondRisk1, "100")); // $1000, equity 0% -> buy $300

        ProposedTrade equityBuy = engine.propose(client, holdings, List.of(equityPricedAt7, bondRisk1, cash))
                .stream()
                .filter(t -> t.product() == equityPricedAt7)
                .findFirst()
                .orElseThrow();

        // $300 / $7 = 42.857142... -> 42.8571 (DOWN), not 42.8572 (HALF_UP would round up)
        assertThat(equityBuy.quantity()).isEqualByComparingTo("42.8571");
        assertThat(equityBuy.quantity().scale()).isEqualTo(4);
        assertThat(equityBuy.amount()).isEqualByComparingTo("300.00"); // 42.8571 x 7 = 299.9997
    }

    @Test
    void emptyPortfolioThrows() {
        Client client = client(RiskProfile.BALANCED);

        assertThatThrownBy(() -> engine.propose(client, List.of(), catalogue))
                .isInstanceOf(EmptyPortfolioException.class);
    }

    // ---- helpers -------------------------------------------------------------------------

    private static Client client(RiskProfile profile) {
        return new Client("Test Client", profile);
    }

    private static Product product(String ticker, AssetClass assetClass, int risk, String price) {
        return new Product(ticker, ticker + " fund", assetClass, risk, new BigDecimal(price));
    }

    private static Holding holding(Client client, Product product, String quantity) {
        return new Holding(client, product, new BigDecimal(quantity));
    }

    private static List<ProposedTrade> trades(List<ProposedTrade> trades, TradeSide side) {
        return trades.stream().filter(t -> t.side() == side).toList();
    }

    private static void assertTrade(ProposedTrade trade, Product product, String quantity, String amount) {
        assertThat(trade.product()).isSameAs(product);
        assertThat(trade.quantity()).isEqualByComparingTo(quantity);
        assertThat(trade.amount()).isEqualByComparingTo(amount);
    }
}
