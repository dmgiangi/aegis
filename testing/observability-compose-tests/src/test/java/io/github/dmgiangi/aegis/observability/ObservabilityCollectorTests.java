package io.github.dmgiangi.aegis.observability;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.Socket;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.BindMode;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
final class ObservabilityCollectorTests {

    private static final Path OTEL_COLLECTOR_CONFIG =
            Path.of("..", "..", "docker", "observability", "otel-collector-config.yaml")
                    .toAbsolutePath()
                    .normalize();

    @Container
    private static final GenericContainer<?> OTEL_COLLECTOR =
            new GenericContainer<>(DockerImageName.parse("otel/opentelemetry-collector-contrib:0.123.0"))
                    .withFileSystemBind(
                            OTEL_COLLECTOR_CONFIG.toString(),
                            "/etc/otelcol-contrib/config.yaml",
                            BindMode.READ_ONLY)
                    .withCommand("--config=/etc/otelcol-contrib/config.yaml")
                    .withExposedPorts(4317)
                    .waitingFor(Wait.forListeningPort())
                    .withStartupTimeout(Duration.ofSeconds(60));

    @Test
    void collectorShouldAcceptGrpcConnectionsOnPort4317() throws Exception {
        // Behavior Under Test:
        // The local OTel Collector configuration must expose the OTLP gRPC receiver on port 4317.
        assertThat(OTEL_COLLECTOR.isRunning()).isTrue();

        try (var socket = new Socket(OTEL_COLLECTOR.getHost(), OTEL_COLLECTOR.getMappedPort(4317))) {
            assertThat(socket.isConnected()).isTrue();
        }
    }
}
