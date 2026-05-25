package com.enginex.api;

import com.enginex.error.EvaluationServiceException;
import com.enginex.game.GameState;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpPositionEvaluatorTest {

    @Test
    void buildsEndpointFromBaseVersionAndPath() {
        assertThat(HttpPositionEvaluator.buildEndpoint(
                "http://localhost:8080/",
                "/v1/",
                "/evaluate/"))
                .isEqualTo(URI.create("http://localhost:8080/v1/evaluate"));
    }

    @Test
    void rejectsWebSocketConfiguredEndpoints() {
        String previousEndpoint = System.getProperty("enginex.evaluator.url");
        System.setProperty("enginex.evaluator.url", "ws://localhost:8000/v1/evaluate");
        try {
            assertThatThrownBy(HttpPositionEvaluator::new)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("http or https");
        } finally {
            restoreSystemProperty("enginex.evaluator.url", previousEndpoint);
        }
    }

    @Test
    void returnsEvaluationFromSuccessfulResponse() throws Exception {
        try (TestServer server = startServer(
                List.of(outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":321,\"modelVersion\":\"test\"}", 0)))) {
            HttpPositionEvaluator evaluator = new HttpPositionEvaluator(
                    HttpClient.newHttpClient(),
                    server.endpoint(),
                    Duration.ofSeconds(1),
                    5,
                    Duration.ofMillis(100),
                    Duration.ofSeconds(2),
                    duration -> {
                    });

            int evaluation = evaluator.evaluate(GameState.initial());

            assertThat(evaluation).isEqualTo(321);
            assertThat(server.attemptCount()).isEqualTo(1);
            assertThat(server.capturedRequestBody())
                    .contains("\"apiVersion\":\"v1\"")
                    .contains("\"fen\":\"rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1\"");
        }
    }

    @Test
    void defaultClientUsesHttp11WithoutUpgradeHeaders() throws Exception {
        String previousEndpoint = System.getProperty("enginex.evaluator.url");
        try (TestServer server = startServer(
                List.of(outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":321,\"modelVersion\":\"test\"}", 0)))) {
            System.setProperty("enginex.evaluator.url", server.endpoint().toString());
            try {
                HttpPositionEvaluator evaluator = new HttpPositionEvaluator();

                int evaluation = evaluator.evaluate(GameState.initial());

                assertThat(evaluation).isEqualTo(321);
                assertThat(server.capturedUpgradeHeader()).isNull();
                assertThat(server.capturedHttp2SettingsHeader()).isNull();
                assertThat(server.capturedProtocol()).isEqualTo("HTTP/1.1");
            } finally {
                restoreSystemProperty("enginex.evaluator.url", previousEndpoint);
            }
        }
    }

    @Test
    void retriesTimeoutsUpToTheFifthAttempt() throws Exception {
        try (TestServer server = startServer(List.of(
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":11,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":22,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":33,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":44,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":88,\"modelVersion\":\"test\"}", 0)))) {
            HttpPositionEvaluator evaluator = new HttpPositionEvaluator(
                    HttpClient.newHttpClient(),
                    server.endpoint(),
                    Duration.ofMillis(50),
                    5,
                    Duration.ofMillis(100),
                    Duration.ofSeconds(2),
                    duration -> {
                    });

            int evaluation = evaluator.evaluate(GameState.initial());

            assertThat(evaluation).isEqualTo(88);
            assertThat(server.attemptCount()).isEqualTo(5);
        }
    }

    @Test
    void retriesHttp5xxResponsesUpToTheFifthAttempt() throws Exception {
        try (TestServer server = startServer(List.of(
                outcome(503, "{\"error\":\"unavailable-1\"}", 0),
                outcome(502, "{\"error\":\"unavailable-2\"}", 0),
                outcome(500, "{\"error\":\"unavailable-3\"}", 0),
                outcome(504, "{\"error\":\"unavailable-4\"}", 0),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":15,\"modelVersion\":\"test\"}", 0)))) {
            HttpPositionEvaluator evaluator = new HttpPositionEvaluator(
                    HttpClient.newHttpClient(),
                    server.endpoint(),
                    Duration.ofSeconds(1),
                    5,
                    Duration.ofMillis(100),
                    Duration.ofSeconds(2),
                    duration -> {
                    });

            int evaluation = evaluator.evaluate(GameState.initial());

            assertThat(evaluation).isEqualTo(15);
            assertThat(server.attemptCount()).isEqualTo(5);
        }
    }

    @Test
    void stopsAfterFiveAttemptsOnTimeout() throws Exception {
        try (TestServer server = startServer(List.of(
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":11,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":22,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":33,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":44,\"modelVersion\":\"test\"}", 150),
                outcome(200, "{\"apiVersion\":\"v1\",\"evaluation\":55,\"modelVersion\":\"test\"}", 150)))) {
            HttpPositionEvaluator evaluator = new HttpPositionEvaluator(
                    HttpClient.newHttpClient(),
                    server.endpoint(),
                    Duration.ofMillis(50),
                    5,
                    Duration.ofMillis(100),
                    Duration.ofSeconds(2),
                    duration -> {
                    });

            assertThatThrownBy(() -> evaluator.evaluate(GameState.initial()))
                    .isInstanceOf(EvaluationServiceException.class)
                    .hasMessageContaining("5 attempt");
            assertThat(server.attemptCount()).isEqualTo(5);
        }
    }

    @Test
    void doesNotRetryHttp4xxResponses() throws Exception {
        try (TestServer server = startServer(List.of(outcome(400, "{\"error\":\"bad request\"}", 0)))) {
            HttpPositionEvaluator evaluator = new HttpPositionEvaluator(
                    HttpClient.newHttpClient(),
                    server.endpoint(),
                    Duration.ofSeconds(1),
                    5,
                    Duration.ofMillis(100),
                    Duration.ofSeconds(2),
                    duration -> {
                    });

            assertThatThrownBy(() -> evaluator.evaluate(GameState.initial()))
                    .isInstanceOf(EvaluationServiceException.class)
                    .hasMessageContaining("HTTP 400");
            assertThat(server.attemptCount()).isEqualTo(1);
        }
    }

    @Test
    void doesNotRetryMalformedResponses() throws Exception {
        try (TestServer server = startServer(List.of(outcome(200, "{\"apiVersion\":\"v1\",\"score\":12,\"modelVersion\":\"test\"}", 0)))) {
            HttpPositionEvaluator evaluator = new HttpPositionEvaluator(
                    HttpClient.newHttpClient(),
                    server.endpoint(),
                    Duration.ofSeconds(1),
                    5,
                    Duration.ofMillis(100),
                    Duration.ofSeconds(2),
                    duration -> {
                    });

            assertThatThrownBy(() -> evaluator.evaluate(GameState.initial()))
                    .isInstanceOf(EvaluationServiceException.class)
                    .hasMessageContaining("missing an integer evaluation");
            assertThat(server.attemptCount()).isEqualTo(1);
        }
    }

    private static TestServer startServer(List<AttemptOutcome> outcomes) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        ExecutorService executor = Executors.newCachedThreadPool();
        AtomicInteger attempts = new AtomicInteger();
        AtomicReference<String> lastRequestBody = new AtomicReference<>("");
        AtomicReference<String> lastUpgradeHeader = new AtomicReference<>();
        AtomicReference<String> lastHttp2SettingsHeader = new AtomicReference<>();
        AtomicReference<String> lastProtocol = new AtomicReference<>("");
        server.setExecutor(executor);
        server.createContext("/v1/evaluate", exchange -> handleExchange(
                exchange,
                outcomes,
                attempts,
                lastRequestBody,
                lastUpgradeHeader,
                lastHttp2SettingsHeader,
                lastProtocol));
        server.start();
        return new TestServer(
                server,
                executor,
                attempts,
                lastRequestBody,
                lastUpgradeHeader,
                lastHttp2SettingsHeader,
                lastProtocol);
    }

    private static void handleExchange(
            HttpExchange exchange,
            List<AttemptOutcome> outcomes,
            AtomicInteger attempts,
            AtomicReference<String> lastRequestBody,
            AtomicReference<String> lastUpgradeHeader,
            AtomicReference<String> lastHttp2SettingsHeader,
            AtomicReference<String> lastProtocol) throws IOException {
        int attemptNumber = attempts.getAndIncrement();
        AttemptOutcome outcome = outcomes.get(Math.min(attemptNumber, outcomes.size() - 1));
        lastRequestBody.set(new String(exchange.getRequestBody().readAllBytes()));
        lastUpgradeHeader.set(exchange.getRequestHeaders().getFirst("Upgrade"));
        lastHttp2SettingsHeader.set(exchange.getRequestHeaders().getFirst("HTTP2-Settings"));
        lastProtocol.set(exchange.getProtocol());

        if (outcome.delayMillis() > 0) {
            try {
                Thread.sleep(outcome.delayMillis());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        byte[] body = outcome.body().getBytes();
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        try {
            exchange.sendResponseHeaders(outcome.statusCode(), body.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(body);
            }
        } catch (IOException ignored) {
            // The client can time out and close the socket before the delayed
            // response is written; that is expected for retry tests.
        } finally {
            exchange.close();
        }
    }

    private static AttemptOutcome outcome(int statusCode, String body, long delayMillis) {
        return new AttemptOutcome(statusCode, body, delayMillis);
    }

    private static void restoreSystemProperty(String key, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(key);
            return;
        }
        System.setProperty(key, previousValue);
    }

    private record AttemptOutcome(int statusCode, String body, long delayMillis) {
    }

    private record TestServer(
            HttpServer server,
            ExecutorService executor,
            AtomicInteger attempts,
            AtomicReference<String> lastRequestBody,
            AtomicReference<String> lastUpgradeHeader,
            AtomicReference<String> lastHttp2SettingsHeader,
            AtomicReference<String> lastProtocol) implements AutoCloseable {
        private URI endpoint() {
            return URI.create("http://localhost:" + server.getAddress().getPort() + "/v1/evaluate");
        }

        private int attemptCount() {
            return attempts.get();
        }

        private String capturedRequestBody() {
            return lastRequestBody.get();
        }

        private String capturedUpgradeHeader() {
            return lastUpgradeHeader.get();
        }

        private String capturedHttp2SettingsHeader() {
            return lastHttp2SettingsHeader.get();
        }

        private String capturedProtocol() {
            return lastProtocol.get();
        }

        @Override
        public void close() {
            server.stop(0);
            executor.shutdownNow();
        }
    }
}
