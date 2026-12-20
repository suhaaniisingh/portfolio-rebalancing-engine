package com.portfolio.engine.exception;

/** Thrown when a calculation needs a portfolio value but the client holds nothing. Mapped to HTTP 400. */
public class EmptyPortfolioException extends RuntimeException {

    public EmptyPortfolioException() {
        super("Client has no holdings, so there is nothing to value or rebalance. Add holdings first.");
    }
}
