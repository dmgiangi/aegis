package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ValueObjectValidationTest {

    @Test
    void shouldValidateBasicValueObjectsAndReferences() {
        assertDoesNotThrow(() -> new EpisodeId("episode-1"));
        assertDoesNotThrow(() -> new ResourceId("resource-1"));
        assertDoesNotThrow(() -> new RelationId("relation-1"));
        assertDoesNotThrow(() -> new InteractionType("HTTP_SERVER"));
        assertDoesNotThrow(() -> new DeviationType("FAULT_TIMEOUT"));
        assertDoesNotThrow(() -> new TopologyHash("wl0"));
        assertDoesNotThrow(() -> new MetricReference("metric-1", "cpu.usage", Instant.now(), "m:1"));
        assertDoesNotThrow(() -> new LogReference("log-1", Instant.now(), "l:1"));
    }

    @Test
    void shouldRejectBlankBasicValueObjects() {
        assertThrows(IllegalArgumentException.class, () -> new EpisodeId(" "));
        assertThrows(IllegalArgumentException.class, () -> new ResourceId(" "));
        assertThrows(IllegalArgumentException.class, () -> new RelationId(" "));
        assertThrows(IllegalArgumentException.class, () -> new InteractionType(" "));
        assertThrows(IllegalArgumentException.class, () -> new DeviationType(" "));
        assertThrows(IllegalArgumentException.class, () -> new TopologyHash(" "));
    }
}
