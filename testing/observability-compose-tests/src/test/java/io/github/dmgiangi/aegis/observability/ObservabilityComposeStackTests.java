package io.github.dmgiangi.aegis.observability;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

final class ObservabilityComposeStackTests {

    private static final Path REPOSITORY_ROOT =
            Path.of("..", "..").toAbsolutePath().normalize();
    private static final Path BASE_COMPOSE_FILE = REPOSITORY_ROOT.resolve("docker/compose.base.yml");
    private static final HttpClient HTTP_CLIENT =
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final Map<String, String> OBSERVABILITY_PORTS = Map.ofEntries(
            Map.entry("AEGIS_GRAFANA_PORT", "23000"),
            Map.entry("AEGIS_PROMETHEUS_PORT", "29090"),
            Map.entry("AEGIS_LOKI_PORT", "23100"),
            Map.entry("AEGIS_TEMPO_PORT", "23200"),
            Map.entry("AEGIS_OTEL_GRPC_PORT", "24317"),
            Map.entry("AEGIS_OTEL_HTTP_PORT", "24318"));
    private static Path composeEnvFile;

    @BeforeAll
    static void startComposeStack() throws Exception {
        composeEnvFile = Files.createTempFile("aegis-observability-compose-", ".env");
        Files.writeString(
                composeEnvFile, renderComposeEnvFile(), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        runCompose("up", "-d");

        Awaitility.await()
                .atMost(Duration.ofMinutes(2))
                .pollInterval(Duration.ofSeconds(2))
                .ignoreExceptions()
                .untilAsserted(ObservabilityComposeStackTests::assertObservabilityEndpointsReachable);
    }

    @AfterAll
    static void stopComposeStack() throws Exception {
        try {
            runCompose("down");
        } finally {
            if (composeEnvFile != null) {
                Files.deleteIfExists(composeEnvFile);
            }
        }
    }

    @Test
    void composeStackShouldExposeHealthyObservabilityEndpoints() throws Exception {
        assertObservabilityEndpointsReachable();
    }

    private static void assertObservabilityEndpointsReachable() throws Exception {
        assertHttpStatus(
                "http://127.0.0.1:%s/api/health".formatted(OBSERVABILITY_PORTS.get("AEGIS_GRAFANA_PORT")), 200);
        assertHttpStatus(
                "http://127.0.0.1:%s/-/healthy".formatted(OBSERVABILITY_PORTS.get("AEGIS_PROMETHEUS_PORT")), 200);
        assertHttpStatus("http://127.0.0.1:%s/ready".formatted(OBSERVABILITY_PORTS.get("AEGIS_LOKI_PORT")), 200);
        assertHttpStatus("http://127.0.0.1:%s/ready".formatted(OBSERVABILITY_PORTS.get("AEGIS_TEMPO_PORT")), 200);
        assertGrafanaDatasourcesProvisioned();
        final var aegisOtelGrpcPort = Integer.parseInt(OBSERVABILITY_PORTS.get("AEGIS_OTEL_GRPC_PORT"));
        final var address = InetAddress.getLoopbackAddress();
        try (var socket = new Socket(address, aegisOtelGrpcPort)) {
            assertThat(socket.isConnected()).isTrue();
        }
        // The OTLP HTTP receiver does not expose a health route; connection acceptance is sufficient.
        assertThat(fetchStatusCode("http://127.0.0.1:%s".formatted(OBSERVABILITY_PORTS.get("AEGIS_OTEL_HTTP_PORT"))))
                .isIn(HttpURLConnection.HTTP_OK, HttpURLConnection.HTTP_NOT_FOUND, HttpURLConnection.HTTP_BAD_METHOD);
    }

    private static void assertGrafanaDatasourcesProvisioned() throws Exception {
        var response = fetchResponse(
                "http://127.0.0.1:%s/api/datasources".formatted(OBSERVABILITY_PORTS.get("AEGIS_GRAFANA_PORT")),
                basicAuthHeaders("admin", "admin"));
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body())
                .contains("\"name\":\"Prometheus\"")
                .contains("\"name\":\"Loki\"")
                .contains("\"name\":\"Tempo\"");
    }

    private static void assertHttpStatus(final String url, final int expectedStatus) throws Exception {
        assertThat(fetchStatusCode(url)).isEqualTo(expectedStatus);
    }

    private static int fetchStatusCode(final String url) throws Exception {
        return fetchResponse(url, HttpHeaders.of(Map.of(), (left, right) -> true))
                .statusCode();
    }

    private static HttpResponse<String> fetchResponse(final String url, final HttpHeaders headers) throws Exception {
        var requestBuilder =
                HttpRequest.newBuilder().GET().timeout(Duration.ofSeconds(5)).uri(URI.create(url));
        var flattenedHeaders = flattenHeaders(headers);
        if (flattenedHeaders.length > 0) {
            requestBuilder.headers(flattenedHeaders);
        }
        return HTTP_CLIENT.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String[] flattenHeaders(final HttpHeaders headers) {
        return headers.map().entrySet().stream()
                .flatMap(entry ->
                        entry.getValue().stream().flatMap(value -> java.util.stream.Stream.of(entry.getKey(), value)))
                .toArray(String[]::new);
    }

    private static HttpHeaders basicAuthHeaders(final String username, final String password) {
        var token = java.util.Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return HttpHeaders.of(Map.of("Authorization", java.util.List.of("Basic " + token)), (left, right) -> true);
    }

    private static void runCompose(final String... args) throws Exception {
        var command = new java.util.ArrayList<String>();
        command.add("docker");
        command.add("compose");
        command.add("-f");
        command.add(BASE_COMPOSE_FILE.toString());
        command.add("--env-file");
        command.add(composeEnvFile.toString());
        for (var arg : args) {
            command.add(arg);
        }

        var processBuilder =
                new ProcessBuilder(command).directory(REPOSITORY_ROOT.toFile()).redirectErrorStream(true);

        var process = processBuilder.start();
        var output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();

        assertThat(exitCode)
                .withFailMessage("docker compose %s failed with output:%n%s", String.join(" ", args), output)
                .isZero();
    }

    private static String renderComposeEnvFile() {
        var content = new StringBuilder();
        for (Map.Entry<String, String> entry : new LinkedHashMap<>(OBSERVABILITY_PORTS).entrySet()) {
            content.append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
        }
        return content.toString();
    }
}
