package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class OccurrenceTimeframeTest {

    @Test
    void shouldAcceptCoherentTimeframe() {
        Instant startedAt = Instant.parse("2026-04-19T10:00:00Z");
        Instant detectedAt = Instant.parse("2026-04-19T10:00:05Z");
        Instant endedAt = Instant.parse("2026-04-19T10:00:10Z");

        assertDoesNotThrow(() -> new OccurrenceTimeframe(startedAt, endedAt, detectedAt));
    }

    @Test
    void shouldAcceptDetectedAtAfterEndedAt() {
        Instant startedAt = Instant.parse("2026-04-19T10:00:00Z");
        Instant endedAt = Instant.parse("2026-04-19T10:00:10Z");
        Instant detectedAt = Instant.parse("2026-04-19T10:00:20Z");

        assertDoesNotThrow(() -> new OccurrenceTimeframe(startedAt, endedAt, detectedAt));
    }

    @Test
    void shouldRejectEndedAtBeforeStartedAt() {
        Instant startedAt = Instant.parse("2026-04-19T10:00:00Z");
        Instant detectedAt = Instant.parse("2026-04-19T10:00:05Z");
        Instant endedAt = Instant.parse("2026-04-19T09:59:59Z");

        assertThrows(IllegalArgumentException.class, () -> new OccurrenceTimeframe(startedAt, endedAt, detectedAt));
    }

    @Test
    void shouldRejectDetectedAtBeforeStartedAt() {
        Instant startedAt = Instant.parse("2026-04-19T10:00:00Z");
        Instant detectedAt = Instant.parse("2026-04-19T09:59:59Z");

        assertThrows(IllegalArgumentException.class, () -> new OccurrenceTimeframe(startedAt, null, detectedAt));
    }
}
