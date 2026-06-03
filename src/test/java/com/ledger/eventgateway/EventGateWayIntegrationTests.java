package com.ledger.eventgateway;

import com.ledger.eventgateway.api.dto.EventRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EventGatewayIntegrationTests {

    static WireMockServer wm = new WireMockServer(0);

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        wm.start();
        r.add("account-service.url", () -> "http://localhost:" + wm.port());
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @BeforeEach
    void setup() {
        wm.resetAll();
    }

    @AfterAll
    static void tearDown() { wm.stop(); }

    @Test
    void eventCreation() throws Exception {
        wm.stubFor(com.github.tomakehurst.wiremock.client.WireMock.post(
                        urlMatching("/accounts/.*/transactions"))
                .willReturn(okJson("""
          {"transactionId":"e1","accountId":"A1","newBalance":100.00,"appliedAt":"2024-01-01T00:00:00Z","status":"applied"}
        """)));

        var req = new EventRequest("e1","A1","CREDIT",new BigDecimal("100.00"),"INR", OffsetDateTime.now(), null);

        mvc.perform(post("/events")
                        .header("X-Trace-Id","t1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("processed"));
    }


    @Test
    void validationFailure() throws Exception {
        var reqJson = """
      {"eventId":"","accountId":"A1","type":"CREDIT","amount":-1,"currency":"INR","eventTimestamp":"2024-01-01T00:00:00Z"}
    """;
        mvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(reqJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void accountServiceDownTriggersCircuitBreaker() throws Exception {
        wm.stubFor(
                com.github.tomakehurst.wiremock.client.WireMock.post(
                                urlMatching("/accounts/.*/transactions"))
                        .willReturn(serverError())
        );

        var req = new EventRequest("e3","A1","DEBIT",new BigDecimal("10.00"),"INR", OffsetDateTime.now(), null);

        mvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(req)))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void traceIdPropagation() throws Exception {

        wm.stubFor(
                com.github.tomakehurst.wiremock.client.WireMock.post(
                                urlMatching("/accounts/.*/transactions"))
                        .withHeader("X-Trace-Id", matching("t-prop"))
                        .willReturn(okJson("""
        {
          "transactionId":"e4",
          "accountId":"A1",
          "newBalance":90.00,
          "appliedAt":"2024-01-01T00:00:00Z",
          "status":"applied"
        }
        """))
        );

        var req = new EventRequest("e4","A1","DEBIT",new BigDecimal("10.00"),"INR", OffsetDateTime.now(), null);

        mvc.perform(post("/events")
                        .header("X-Trace-Id", "t-prop")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

}
