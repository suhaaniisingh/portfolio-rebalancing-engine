package com.portfolio.engine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Executes rebalances against the seeded demo clients. {@code @Transactional} on a test class
 * rolls the database back after each test, so executing trades here never affects other tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RebalanceExecutionIntegrationTest {

    private static final long AVERY_CONSERVATIVE = 1L; // SELL FIGOV approved, BUY EQGRO flagged
    private static final long JORDAN_ON_TARGET = 2L;
    private static final long SAM_ALL_APPROVED = 3L;    // sells all of his CASHX

    @Autowired
    private MockMvc mockMvc;

    @Test
    void flaggedTradesAreNotAppliedButApprovedOnesAre() throws Exception {
        mockMvc.perform(post("/api/clients/{id}/rebalance/execute", AVERY_CONSERVATIVE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.executedCount").value(1))
                .andExpect(jsonPath("$.flaggedCount").value(1));

        mockMvc.perform(get("/api/clients/{id}/holdings", AVERY_CONSERVATIVE))
                .andExpect(jsonPath("$[?(@.ticker == 'FIGOV')].quantity").value(226.9046)) // 300 - 73.0954
                .andExpect(jsonPath("$[?(@.ticker == 'EQGRO')].quantity").value(10.0));    // flagged BUY: unchanged
    }

    @Test
    void everyTradeApprovedOrFlaggedGetsAnAuditEntry() throws Exception {
        mockMvc.perform(post("/api/clients/{id}/rebalance/execute", AVERY_CONSERVATIVE))
                .andExpect(status().isOk());

        // Newest first: the EQGRO buy was recorded after the FIGOV sell
        mockMvc.perform(get("/api/clients/{id}/audit-log", AVERY_CONSERVATIVE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].ticker").value("EQGRO"))
                .andExpect(jsonPath("$[0].side").value("BUY"))
                .andExpect(jsonPath("$[0].quantity").value(20.9298))
                .andExpect(jsonPath("$[0].status").value("FLAGGED"))
                .andExpect(jsonPath("$[0].violations[0].ruleName").value("SUITABILITY"))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andExpect(jsonPath("$[1].ticker").value("FIGOV"))
                .andExpect(jsonPath("$[1].status").value("APPROVED"))
                .andExpect(jsonPath("$[1].violations").value(empty()));
    }

    @Test
    void sellingAWholePositionRemovesTheHoldingAndBuysAreAdded() throws Exception {
        mockMvc.perform(post("/api/clients/{id}/rebalance/execute", SAM_ALL_APPROVED))
                .andExpect(jsonPath("$.executedCount").value(4))
                .andExpect(jsonPath("$.flaggedCount").value(0));

        mockMvc.perform(get("/api/clients/{id}/holdings", SAM_ALL_APPROVED))
                .andExpect(jsonPath("$[*].ticker").value(not(hasItem("CASHX"))))
                .andExpect(jsonPath("$[?(@.ticker == 'FIGOV')].quantity").value(82.2572))  // 20 + 62.2572
                .andExpect(jsonPath("$[?(@.ticker == 'EQIDX')].quantity").value(224.972)); // 240 - 15.0280

        mockMvc.perform(get("/api/clients/{id}/audit-log", SAM_ALL_APPROVED))
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void portfolioOnTargetExecutesNothingAndLogsNothing() throws Exception {
        mockMvc.perform(post("/api/clients/{id}/rebalance/execute", JORDAN_ON_TARGET))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trades").value(empty()));

        mockMvc.perform(get("/api/clients/{id}/audit-log", JORDAN_ON_TARGET))
                .andExpect(jsonPath("$").value(empty()));
    }

    @Test
    void auditLogForMissingClientReturns404() throws Exception {
        mockMvc.perform(get("/api/clients/99/audit-log"))
                .andExpect(status().isNotFound());
    }
}
