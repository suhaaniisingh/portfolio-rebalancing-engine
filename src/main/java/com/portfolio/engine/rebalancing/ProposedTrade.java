package com.portfolio.engine.rebalancing;

import com.portfolio.engine.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A trade the rebalancing engine suggests. Nothing has been checked or executed yet.
 *
 * @param amount the dollar value of this exact quantity at the current price (quantity x price),
 *               so it is what the trade would really cost or raise after rounding the quantity down
 */
public record ProposedTrade(Product product, TradeSide side, BigDecimal quantity, BigDecimal amount) {

    public static ProposedTrade of(Product product, TradeSide side, BigDecimal quantity) {
        BigDecimal amount = quantity.multiply(product.getCurrentPrice()).setScale(2, RoundingMode.HALF_UP);
        return new ProposedTrade(product, side, quantity, amount);
    }
}
