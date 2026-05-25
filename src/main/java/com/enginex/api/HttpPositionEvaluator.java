package com.enginex.api;

import com.enginex.error.EvaluationServiceException;
import com.enginex.game.GameState;
import com.enginex.game.parsers.FenSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HttpPositionEvaluator implements PositionEvaluator {
    private static final Logger BENCHMARK_LOGGER = LoggerFactory.getLogger("com.enginex.benchmark");
    private static final Pattern EVALUATION_PATTERN = Pattern.compile("\"evaluation\"\\s*:\\s*(-?\\d+)");

    private static final com.typesafe.config.Config CONFIG = com.typesafe.config.ConfigFactory.load();
    private static final String API_VERSION = CONFIG.getString("api.version");
    private static final String DEFAULT_BASE = CONFIG.getString("evaluator.base");
    private static final String DEFAULT_PATH = CONFIG.getString("evaluator.path");
    private static final Duration DEFAULT_CONNECT_TIMEOUT = CONFIG.getDuration("evaluator.connect.timeout");
    private static final Duration DEFAULT_REQUEST_TIMEOUT = CONFIG.getDuration("evaluator.request.timeout");
    private static final int DEFAULT_MAX_ATTEMPTS = CONFIG.getInt("evaluator.max.attempts");
    private static final Duration DEFAULT_INITIAL_BACKOFF = CONFIG.getDuration("evaluator.initial.backoff");
    private static final Duration DEFAULT_MAX_BACKOFF = CONFIG.getDuration("evaluator.max.backoff");

    private final HttpClient httpClient;
    private final URI endpoint;
    private final Duration requestTimeout;
    private final int maxAttempts;
    private final Duration initialBackoff;
    private final Duration maxBackoff;
    private final Sleeper sleeper;

    public HttpPositionEvaluator() {
        this(
                buildHttpClient(),
                resolveEndpoint(),
                DEFAULT_REQUEST_TIMEOUT,
                DEFAULT_MAX_ATTEMPTS,
                DEFAULT_INITIAL_BACKOFF,
                DEFAULT_MAX_BACKOFF,
                duration -> Thread.sleep(duration.toMillis()));
    }

    HttpPositionEvaluator(
            HttpClient httpClient,
            URI endpoint,
            Duration requestTimeout,
            int maxAttempts,
            Duration initialBackoff,
            Duration maxBackoff,
            Sleeper sleeper) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
        this.endpoint = Objects.requireNonNull(endpoint, "endpoint");
        this.requestTimeout = Objects.requireNonNull(requestTimeout, "requestTimeout");
        this.initialBackoff = Objects.requireNonNull(initialBackoff, "initialBackoff");
        this.maxBackoff = Objects.requireNonNull(maxBackoff, "maxBackoff");
        this.sleeper = Objects.requireNonNull(sleeper, "sleeper");
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        this.maxAttempts = maxAttempts;
    }

    @Override
    public int evaluate(GameState gameState) {
        Instant startTime = Instant.now();
        BENCHMARK_LOGGER.info("started .evaluate at {}", startTime);
        
        HttpRequest request = buildRequest(FenSerializer.toFen(gameState));
        EvaluationServiceException lastFailure = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                HttpResponse<String> response = httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                int statusCode = response.statusCode();
                if (statusCode >= 200 && statusCode < 300) {
                    int evaluation = parseEvaluation(response.body());
                    Instant endTime = Instant.now();
                    BENCHMARK_LOGGER.info("ended .evaluate at {}", endTime);
                    return evaluation;
                }

                if (statusCode >= 500 && attempt < maxAttempts) {
                    sleepBeforeRetry(attempt);
                    continue;
                }

                Instant endTime = Instant.now();
                BENCHMARK_LOGGER.info("ended .evaluate at {}", endTime);
                throw buildHttpFailure(statusCode, response.body(), attempt);
            } catch (HttpTimeoutException | ConnectException exception) {
                lastFailure = new EvaluationServiceException(
                        "Evaluator request failed after " + attempt + " attempt(s)",
                        exception);
                if (attempt == maxAttempts) {
                    Instant endTime = Instant.now();
                    BENCHMARK_LOGGER.info("ended .evaluate at {}", endTime);
                    throw lastFailure;
                }
                sleepBeforeRetry(attempt);
            } catch (IOException exception) {
                Instant endTime = Instant.now();
                BENCHMARK_LOGGER.info("ended .evaluate at {}", endTime);
                throw new EvaluationServiceException("Evaluator request failed", exception);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                Instant endTime = Instant.now();
                BENCHMARK_LOGGER.info("ended .evaluate at {}", endTime);
                throw new EvaluationServiceException("Evaluator request interrupted", exception);
            }
        }

        Instant endTime = Instant.now();
        BENCHMARK_LOGGER.info("ended .evaluate at {}", endTime);
        throw lastFailure == null
                ? new EvaluationServiceException("Evaluator request failed without a response")
                : lastFailure;
    }

    private HttpRequest buildRequest(String fen) {
        return HttpRequest.newBuilder(endpoint)
                .timeout(requestTimeout)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(buildRequestBody(fen), StandardCharsets.UTF_8))
                .build();
    }

    private int parseEvaluation(String responseBody) {
        Matcher matcher = EVALUATION_PATTERN.matcher(responseBody);
        if (!matcher.find()) {
            throw new EvaluationServiceException("Evaluator response is missing an integer evaluation");
        }
        return Integer.parseInt(matcher.group(1));
    }

    private EvaluationServiceException buildHttpFailure(int statusCode, String responseBody, int attempt) {
        String message = "Evaluator service returned HTTP " + statusCode;
        if (statusCode >= 500) {
            message += " after " + attempt + " attempt(s)";
        }
        if (responseBody != null && !responseBody.isBlank()) {
            message += ": " + responseBody;
        }
        return new EvaluationServiceException(message);
    }

    private void sleepBeforeRetry(int attempt) {
        long multiplier = 1L << Math.max(0, attempt - 1); // bitshift to emulate 2^n
        long delayMillis = Math.min(maxBackoff.toMillis(), initialBackoff.toMillis() * multiplier);
        try {
            sleeper.sleep(Duration.ofMillis(delayMillis));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new EvaluationServiceException("Retry backoff interrupted", exception);
        }
    }

    private static String buildRequestBody(String fen) {
        return "{\"apiVersion\":\"%s\",\"fen\":\"%s\"}".formatted(API_VERSION, fen);
    }

    private static HttpClient buildHttpClient() {
        return HttpClient.newBuilder()
                .connectTimeout(DEFAULT_CONNECT_TIMEOUT)
                .version(HttpClient.Version.HTTP_1_1)
                .build();
    }

    private static URI resolveEndpoint() {
        String configuredEndpoint = System.getProperty("enginex.evaluator.url");
        if (configuredEndpoint == null || configuredEndpoint.isBlank()) {
            configuredEndpoint = System.getenv("ENGINE_X_EVALUATOR_URL");
        }
        if (configuredEndpoint == null || configuredEndpoint.isBlank()) {
            return buildEndpoint(DEFAULT_BASE, API_VERSION, DEFAULT_PATH);
        }
        return validateRestEndpoint(URI.create(configuredEndpoint));
    }

    static URI buildEndpoint(String base, String apiVersion, String path) {
        StringBuilder endpoint = new StringBuilder(stripTrailingSlashes(base));
        appendPathSegment(endpoint, apiVersion);
        appendPathSegment(endpoint, path);
        return validateRestEndpoint(URI.create(endpoint.toString()));
    }

    private static URI validateRestEndpoint(URI endpoint) {
        String scheme = endpoint.getScheme();
        if (scheme == null
                || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("Evaluator endpoint must use http or https");
        }
        return endpoint;
    }

    private static void appendPathSegment(StringBuilder endpoint, String segment) {
        String normalizedSegment = stripSurroundingSlashes(segment);
        if (!normalizedSegment.isEmpty()) {
            endpoint.append('/').append(normalizedSegment);
        }
    }

    private static String stripTrailingSlashes(String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        return value.substring(0, end);
    }

    private static String stripSurroundingSlashes(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && value.charAt(start) == '/') {
            start++;
        }
        while (end > start && value.charAt(end - 1) == '/') {
            end--;
        }
        return value.substring(start, end);
    }

    @FunctionalInterface
    interface Sleeper {
        void sleep(Duration duration) throws InterruptedException;
    }
}
