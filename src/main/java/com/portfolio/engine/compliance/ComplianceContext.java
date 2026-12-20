package com.portfolio.engine.compliance;

import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Holding;

import java.util.List;

/**
 * Everything a rule may need to know about the client when judging a trade. Rules that only
 * need the client (like suitability) ignore the holdings. Rules that need the portfolio (like a
 * concentration limit) can use them. Bundling them in one object means new rules never force a
 * change to the {@link ComplianceRule} interface.
 */
public record ComplianceContext(Client client, List<Holding> holdings) {
}
