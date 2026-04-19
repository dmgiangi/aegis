package io.github.dmgiangi.aegis.configserver;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AegisConfigServerApplicationTests {

    @LocalServerPort
    private int port;

    @Test
    @SuppressWarnings("unchecked")
    void healthEndpointReportsUp() {
        RestClient restClient = restClient();
        Map<String, Object> response = restClient.get()
                .uri("/actuator/health")
                .retrieve()
                .body(Map.class);

        Objects.requireNonNull(response, "response must not be null");
        assertThat(response).containsEntry("status", "UP");
    }

    @Test
    @SuppressWarnings("unchecked")
    void configServerServesPropertiesFromTheNativeBackend() {
        RestClient restClient = restClient();
        Map<String, Object> response = restClient.get()
                .uri("/demo-service/default")
                .retrieve()
                .body(Map.class);

        Objects.requireNonNull(response, "response must not be null");
        assertThat(response).containsEntry("name", "demo-service");
        assertThat(response).containsEntry("label", null);
        assertThat(response.get("profiles")).asList().containsExactly("default");

        List<Map<String, Object>> propertySources = (List<Map<String, Object>>) response.get("propertySources");
        Objects.requireNonNull(propertySources, "propertySources must not be null");
        assertThat(propertySources).isNotEmpty();
        assertThat(propertySources.getFirst()).containsEntry("name", "classpath:/config/demo-service.yaml");

        Map<String, Object> source = (Map<String, Object>) propertySources.getFirst().get("source");
        assertThat(source).containsEntry("demo.greeting", "hello from aegis config server");
    }

    @Test
    @SuppressWarnings("unchecked")
    void missingApplicationReturnsAnEmptyPropertySourceList() {
        RestClient restClient = restClient();
        Map<String, Object> response = restClient.get()
                .uri("/missing-service/default")
                .retrieve()
                .body(Map.class);

        Objects.requireNonNull(response, "response must not be null");
        assertThat(response).containsEntry("name", "missing-service");
        assertThat(response.get("profiles")).asList().containsExactly("default");
        assertThat(response.get("propertySources")).asList().isEmpty();
    }

    private RestClient restClient() {
        return RestClient.builder()
                .baseUrl("http://localhost:%d".formatted(port))
                .build();
    }
}
