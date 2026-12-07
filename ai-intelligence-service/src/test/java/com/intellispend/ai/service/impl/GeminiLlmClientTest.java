package com.intellispend.ai.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.intellispend.ai.dto.CopilotChatRequest.FinancialContext;
import com.intellispend.ai.service.LlmClient;

class GeminiLlmClientTest {

    @Test
    void fallsBackToDeterministicAffordabilityAnalysisWithoutApiKey() {
        GeminiLlmClient client = new GeminiLlmClient(
                RestClient.builder(), "https://generativelanguage.googleapis.com/v1beta", "", "gemini-2.0-flash");

        FinancialContext ctx = new FinancialContext(
                new BigDecimal("90000"),
                new BigDecimal("40000"),
                new BigDecimal("120000"),
                new BigDecimal("15000"),
                List.of("RENT", "FOOD"));

        LlmClient.LlmReply reply = client.generateFinancialAdvice(
                "Can I afford to purchase a laptop worth ₹75,000 next month?", ctx, List.of());

        assertThat(reply.provider()).isEqualTo("CONTEXT_ENGINE_FALLBACK");
        assertThat(reply.text()).contains("YES, affordable");
        assertThat(reply.highlights()).isNotEmpty();
    }

    @Test
    void callsGeminiApiWhenApiKeyIsConfigured() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=fake-key"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                          "candidates": [
                            {
                              "content": {
                                "parts": [
                                  { "text": "Yes, your monthly surplus comfortably supports the laptop purchase." }
                                ]
                              }
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        GeminiLlmClient client = new GeminiLlmClient(
                builder, "https://generativelanguage.googleapis.com/v1beta", "fake-key", "gemini-2.0-flash");

        LlmClient.LlmReply reply = client.generateFinancialAdvice("Can I afford a laptop?", null, List.of());

        assertThat(reply.provider()).isEqualTo("GEMINI:gemini-2.0-flash");
        assertThat(reply.text()).contains("comfortably supports");
        server.verify();
    }
}
