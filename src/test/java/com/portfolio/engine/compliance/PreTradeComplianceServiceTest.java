package com.portfolio.engine.compliance;

import com.portfolio.engine.model.AssetClass;
import com.portfolio.engine.model.Client;
import com.portfolio.engine.model.Product;
import com.portfolio.engine.model.RiskProfile;
import com.portfolio.engine.rebalancing.ProposedTrade;
import com.portfolio.engine.rebalancing.TradeSide;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The rules are Mockito mocks, so these tests check only the service's own logic (combining
 * results into APPROVED / FLAGGED), not any real rule.
 */
class PreTradeComplianceServiceTest {

    private final ProposedTrade trade = ProposedTrade.of(
            new Product("TEST", "Test fund", AssetClass.EQUITY, 3, new BigDecimal("10")),
            TradeSide.BUY,
            new BigDecimal("5"));

    private final ComplianceContext context =
            new ComplianceContext(new Client("Test Client", RiskProfile.BALANCED), List.of());

    @Test
    void noViolationsMeansApproved() {
        ComplianceRule passingRule = ruleReturning(Optional.empty());
        PreTradeComplianceService service = new PreTradeComplianceService(List.of(passingRule));

        ComplianceResult result = service.check(trade, context);

        assertThat(result.status()).isEqualTo(ComplianceStatus.APPROVED);
        assertThat(result.violations()).isEmpty();
        verify(passingRule).check(trade, context);
    }

    @Test
    void oneViolationMeansFlagged() {
        Violation violation = new Violation("RULE_A", "Rule A failed");
        PreTradeComplianceService service = new PreTradeComplianceService(List.of(
                ruleReturning(Optional.empty()),
                ruleReturning(Optional.of(violation))));

        ComplianceResult result = service.check(trade, context);

        assertThat(result.status()).isEqualTo(ComplianceStatus.FLAGGED);
        assertThat(result.violations()).containsExactly(violation);
    }

    @Test
    void twoViolatedRulesAreBothListed() {
        Violation first = new Violation("RULE_A", "Rule A failed");
        Violation second = new Violation("RULE_B", "Rule B failed");
        PreTradeComplianceService service = new PreTradeComplianceService(List.of(
                ruleReturning(Optional.of(first)),
                ruleReturning(Optional.of(second))));

        ComplianceResult result = service.check(trade, context);

        assertThat(result.status()).isEqualTo(ComplianceStatus.FLAGGED);
        assertThat(result.violations()).containsExactly(first, second);
    }

    private ComplianceRule ruleReturning(Optional<Violation> outcome) {
        ComplianceRule rule = mock(ComplianceRule.class);
        when(rule.check(trade, context)).thenReturn(outcome);
        return rule;
    }
}
