package com.portfolio.engine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End to end through the real app and seeded H2 data: the engine proposes trades for the demo
 * CONSERVATIVE client, and the real compliance rules flag the unsuitable buy.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RebalancePreviewIntegrationTest {

    private static final long AVERY_CONSERVATIVE = 1L;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void previewProposesTradesAndFlagsTheUnsuitableBuy() throws Exception {
        mockMvc.perform(post("/api/clients/{id}/rebalance/preview", AVERY_CONSERVATIVE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trades.length()").value(2))
                .andExpect(jsonPath("$.trades[0].ticker").value("FIGOV"))
                .andExpect(jsonPath("$.trades[0].side").value("SELL"))
                .andExpect(jsonPath("$.trades[0].status").value("APPROVED"))
                .andExpect(jsonPath("$.trades[1].ticker").value("EQGRO"))
                .andExpect(jsonPath("$.trades[1].side").value("BUY"))
                .andExpect(jsonPath("$.trades[1].status").value("FLAGGED"))
                .andExpect(jsonPath("$.trades[1].violations[0].message")
                        .value("Product risk 4 exceeds max 2 for CONSERVATIVE client."));
    }

    @Test
    void previewDoesNotChangeHoldings() throws Exception {
        mockMvc.perform(post("/api/clients/{id}/rebalance/preview", AVERY_CONSERVATIVE))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/clients/{id}/holdings", AVERY_CONSERVATIVE))
                .andExpect(jsonPath("$[?(@.ticker == 'FIGOV')].quantity").value(300.0))
                .andExpect(jsonPath("$[?(@.ticker == 'EQGRO')].quantity").value(10.0));
    }
}
