package com.portfolio.engine.compliance;

import com.portfolio.engine.model.Holding;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.TradeSide;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * No single product may make up more than 40% of a client's portfolio after a BUY.
 * Selling is always allowed, because it can only lower concentration.
 *
 * The portfolio total is taken as unchanged by the trade: a rebalance moves money between
 * products (sells fund buys) rather than adding new money.
 */
@Component
public class ConcentrationRule implements ComplianceRule {

    public static final BigDecimal MAX_PRODUCT_PERCENT = new BigDecimal("40");

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public String name() {
        return "CONCENTRATION";
    }

    @Override
    public Optional<Violation> check(ProposedTrade trade, ComplianceContext context) {
        if (trade.side() == TradeSide.SELL) {
            return Optional.empty();
        }

        BigDecimal portfolioTotal = context.holdings().stream()
                .map(Holding::marketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (portfolioTotal.signum() == 0) {
            return Optional.empty(); // nothing to measure against; the engine never trades an empty portfolio
        }

        String ticker = trade.product().getTicker();
        BigDecimal productValueAfter = context.holdings().stream()
                .filter(holding -> holding.getProduct().getTicker().equals(ticker))
                .map(Holding::marketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(trade.amount());

        // Exact comparison (value x 100 > 40 x total), so rounding can't let a trade slip through
        boolean overLimit = productValueAfter.multiply(HUNDRED)
                .compareTo(MAX_PRODUCT_PERCENT.multiply(portfolioTotal)) > 0;
        if (!overLimit) {
            return Optional.empty();
        }

        BigDecimal percentAfter = productValueAfter.multiply(HUNDRED).divide(portfolioTotal, 2, RoundingMode.HALF_UP);
        return Optional.of(new Violation(name(),
                "Product " + ticker + " would be " + percentAfter + "% of the portfolio after this trade, exceeding max "
                        + MAX_PRODUCT_PERCENT + "%."));
    }
}
