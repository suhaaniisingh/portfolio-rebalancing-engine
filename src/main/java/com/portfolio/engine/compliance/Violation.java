package com.portfolio.engine.compliance;

/** One broken rule: which rule, and a plain-English explanation an advisor can read. */
public record Violation(String ruleName, String message) {
}
