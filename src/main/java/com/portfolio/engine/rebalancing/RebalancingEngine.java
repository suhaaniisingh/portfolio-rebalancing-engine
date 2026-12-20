package com.portfolio.engine.rebalancing;

import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Holding;
import com.portfolio.engine.model.PortfolioValuation;
import com.portfolio.engine.model.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Compares a client's holdings with their risk profile's target mix and proposes the trades
 * needed to get back on target. It only proposes trades. It does not check compliance, touch
 * the database or change any holdings.
 */
@Component
public class RebalancingEngine {

    /** Asset classes within this many percentage points of their target are left alone. */
    public static final BigDecimal DRIFT_TOLERANCE_PERCENT = new BigDecimal("5");

    /** Quantities allow fractional units, like fractional shares. */
    private static final int QUANTITY_SCALE = 4;

    /** Lowest risk first. Ticker breaks ties so the result is always the same. */
    private static final Comparator<Product> LOWEST_RISK_FIRST =
            Comparator.comparingInt(Product::getRiskRating).thenComparing(Product::getTicker);

    /**
     * @param catalogue every product the client could buy, used when they hold nothing in an
     *                  underweight asset class
     * @return sells first, then buys (as a real platform would, so sales can fund purchases)
     */
    public List<ProposedTrade> propose(Client client, List<Holding> holdings, List<Product> catalogue) {
        PortfolioValuation valuation = PortfolioValuation.of(holdings); // throws on an empty portfolio
        BigDecimal total = valuation.getTotalValue();
        BigDecimal tolerance = percentOf(total, DRIFT_TOLERANCE_PERCENT);

        List<ProposedTrade> sells = new ArrayList<>();
        List<ProposedTrade> buys = new ArrayList<>();

        for (AssetClass assetClass : AssetClass.values()) {
            BigDecimal targetValue = percentOf(total, client.getRiskProfile().targetPercentFor(assetClass));
            // Positive = overweight (too much money in this class), negative = underweight.
            // Working in dollars instead of rounded percentages keeps the maths exact.
            BigDecimal excess = valuation.valueOf(assetClass).subtract(targetValue);

            if (excess.abs().compareTo(tolerance) <= 0) {
                continue;
            }
            if (excess.signum() > 0) {
                sells.addAll(sellProportionally(holdingsIn(assetClass, holdings), excess));
            } else {
                Product product = chooseProductToBuy(assetClass, holdings, catalogue);
                buy(product, excess.negate()).ifPresent(buys::add);
            }
        }

        List<ProposedTrade> trades = new ArrayList<>(sells);
        trades.addAll(buys);
        return trades;
    }

    /**
     * Sells {@code sellAmount} dollars from the class, split across its holdings in proportion to
     * their value. Selling proportionally to value is the same as selling the same fraction of
     * every holding, so each quantity is holding quantity x (sellAmount / class value).
     */
    private List<ProposedTrade> sellProportionally(List<Holding> classHoldings, BigDecimal sellAmount) {
        BigDecimal classValue = classHoldings.stream()
                .map(Holding::marketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<ProposedTrade> trades = new ArrayList<>();
        for (Holding holding : classHoldings) {
            BigDecimal quantity = holding.getQuantity()
                    .multiply(sellAmount)
                    .divide(classValue, QUANTITY_SCALE, RoundingMode.DOWN);
            if (quantity.signum() > 0) {
                trades.add(ProposedTrade.of(holding.getProduct(), TradeSide.SELL, quantity));
            }
        }
        return trades;
    }

    private Optional<ProposedTrade> buy(Product product, BigDecimal buyAmount) {
        BigDecimal quantity = buyAmount.divide(product.getCurrentPrice(), QUANTITY_SCALE, RoundingMode.DOWN);
        return quantity.signum() > 0
                ? Optional.of(ProposedTrade.of(product, TradeSide.BUY, quantity))
                : Optional.empty();
    }

    /**
     * Prefer the lowest-risk product the client already holds in this class. If they hold
     * nothing in it, fall back to the lowest-risk product in the catalogue.
     */
    private Product chooseProductToBuy(AssetClass assetClass, List<Holding> holdings, List<Product> catalogue) {
        return holdings.stream()
                .map(Holding::getProduct)
                .filter(product -> product.getAssetClass() == assetClass)
                .min(LOWEST_RISK_FIRST)
                .or(() -> catalogue.stream()
                        .filter(product -> product.getAssetClass() == assetClass)
                        .min(LOWEST_RISK_FIRST))
                .orElseThrow(() -> new IllegalStateException("No product in the catalogue for " + assetClass));
    }

    private static List<Holding> holdingsIn(AssetClass assetClass, List<Holding> holdings) {
        return holdings.stream()
                .filter(holding -> holding.getProduct().getAssetClass() == assetClass)
                .toList();
    }

    /** {@code percent}% of {@code amount}. Dividing by 100 is just moving the decimal point, so it's exact. */
    private static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        return amount.multiply(percent).movePointLeft(2);
    }
}
