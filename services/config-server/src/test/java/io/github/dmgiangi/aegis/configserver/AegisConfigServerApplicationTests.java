package io.github.dmgiangi.aegis.configserver;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AegisConfigServerApplicationTests {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
    }

    @Test
    void configServerServesPropertiesFromTheNativeBackend() {
        RestClient restClient = RestClient.builder()
                .baseUrl("http://localhost:%d".formatted(port))
                .build();
        Map response = restClient.get()
                .uri("/demo-service/default")
                .retrieve()
                .body(Map.class);

        assertThat(response).isNotNull();
        assertThat(response).containsEntry("name", "demo-service");
        assertThat(response).containsKey("propertySources");
        assertThat(response.get("propertySources")).asList().isNotEmpty();
    }
}
