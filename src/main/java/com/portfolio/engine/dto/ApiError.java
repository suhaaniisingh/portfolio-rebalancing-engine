package com.portfolio.engine.dto;

import java.time.Instant;

/** The single JSON shape every error response uses. */
public record ApiError(int status, String message, Instant timestamp) {

    public static ApiError of(int status, String message) {
        return new ApiError(status, message, Instant.now());
    }
}
