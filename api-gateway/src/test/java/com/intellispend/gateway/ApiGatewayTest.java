package com.intellispend.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.intellispend.common.security.JwtTokenProvider;
import com.sun.net.httpserver.HttpServer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ApiGatewayTest {

    private static HttpServer downstreamServer;
    private static int downstreamPort;

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @BeforeAll
    static void startDownstreamMock() throws IOException {
        downstreamServer = HttpServer.create(new InetSocketAddress(0), 0);
        downstreamPort = downstreamServer.getAddress().getPort();
        downstreamServer.createContext("/api/v1/accounts", exchange -> {
            String userIdHeader = exchange.getRequestHeaders().getFirst("X-User-Id");
            String corrHeader = exchange.getRequestHeaders().getFirst("X-Correlation-Id");
            String body = "{\"forwardedUserId\":\"" + userIdHeader + "\",\"correlationPresent\":" + (corrHeader != null) + "}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        downstreamServer.createContext("/api/v1/auth/login", exchange -> {
            String corrHeader = exchange.getRequestHeaders().getFirst("X-Correlation-Id");
            String body = "{\"publicRoute\":true,\"correlationPresent\":" + (corrHeader != null) + "}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        downstreamServer.createContext("/api/v1/ai/copilot/chat", exchange -> {
            String userIdHeader = exchange.getRequestHeaders().getFirst("X-User-Id");
            String body = "{\"aiRoutedUserId\":\"" + userIdHeader + "\"}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        downstreamServer.start();
    }

    @AfterAll
    static void stopDownstreamMock() {
        if (downstreamServer != null) {
            downstreamServer.stop(0);
        }
    }

    @DynamicPropertySource
    static void overrideRoute(DynamicPropertyRegistry registry) {
        registry.add("AUTH_SERVICE_URL", () -> "http://localhost:" + downstreamPort);
        registry.add("FINANCE_SERVICE_URL", () -> "http://localhost:" + downstreamPort);
        registry.add("AI_SERVICE_URL", () -> "http://localhost:" + downstreamPort);
    }

    @Test
    void rejectsProtectedRouteWithoutToken() {
        webTestClient.get()
                .uri("/api/v1/accounts")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.code").isEqualTo("UNAUTHORIZED");
    }

    @Test
    void rejectsProtectedRouteWithInvalidToken() {
        webTestClient.get()
                .uri("/api/v1/accounts")
                .header("Authorization", "Bearer invalid.jwt.token")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void forwardsAuthenticatedRequestWithUserAndCorrelationHeaders() {
        String token = jwtTokenProvider.generateToken(777L, "gateway@intellispend.ai", List.of("ROLE_USER"));

        webTestClient.get()
                .uri("/api/v1/accounts")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> {
                    assertThat(body).contains("\"forwardedUserId\":\"777\"");
                    assertThat(body).contains("\"correlationPresent\":true");
                });
    }

    @Test
    void allowsPublicAuthRouteWithoutTokenAndRoutesAiPathWithJwt() {
        webTestClient.get()
                .uri("/api/v1/auth/login")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> {
                    assertThat(body).contains("\"publicRoute\":true");
                    assertThat(body).contains("\"correlationPresent\":true");
                });

        String token = jwtTokenProvider.generateToken(888L, "ai@intellispend.ai", List.of("ROLE_USER"));
        webTestClient.get()
                .uri("/api/v1/ai/copilot/chat")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("\"aiRoutedUserId\":\"888\""));
    }
}
