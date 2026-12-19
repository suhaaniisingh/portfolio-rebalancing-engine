package com.portfolio.engine.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AddHoldingRequest(
        @NotBlank String ticker,
        // fraction = 4 rejects quantities the database would otherwise silently round
        @NotNull @Positive @Digits(integer = 15, fraction = 4) BigDecimal quantity
) {
}
