package com.portfolio.engine.controller;

import com.portfolio.engine.dto.ClientResponse;
import com.portfolio.engine.dto.CreateClientRequest;
import com.portfolio.engine.exception.ResourceNotFoundException;
import com.portfolio.engine.model.RiskProfile;
import com.portfolio.engine.service.ClientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Loads only the web layer (this controller, JSON handling, validation and the exception
 * handler). The service is a mock, so no database is involved.
 */
@WebMvcTest(ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClientService clientService;

    @Test
    void validCreateReturns201() throws Exception {
        when(clientService.create(any(CreateClientRequest.class))).thenReturn(
                new ClientResponse(1L, "Avery Morgan", RiskProfile.CONSERVATIVE, Instant.parse("2026-01-01T00:00:00Z")));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Avery Morgan", "riskProfile": "CONSERVATIVE"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Avery Morgan"))
                .andExpect(jsonPath("$.riskProfile").value("CONSERVATIVE"));
    }

    @Test
    void blankNameAndMissingRiskProfileReturn400WithBothErrors() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("name: must not be blank; riskProfile: must not be null"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(clientService, never()).create(any());
    }

    @Test
    void unknownRiskProfileReturns400() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Avery Morgan", "riskProfile": "AGGRESSIVE"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "riskProfile: 'AGGRESSIVE' is not valid, expected one of [CONSERVATIVE, BALANCED, GROWTH]"));
    }

    @Test
    void missingClientReturns404() throws Exception {
        when(clientService.findById(99L)).thenThrow(new ResourceNotFoundException("Client 99 not found"));

        mockMvc.perform(get("/api/clients/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Client 99 not found"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
