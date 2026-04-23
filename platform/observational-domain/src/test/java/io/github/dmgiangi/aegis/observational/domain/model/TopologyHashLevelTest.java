package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TopologyHashLevelTest {

    @Test
    void shouldAcceptValidHashLevel() {
        assertDoesNotThrow(() -> new TopologyHashLevel(new TopologyHash("wl1"), true));
    }

    @Test
    @SuppressWarnings("NullAway")
    void shouldRejectNullHash() {
        assertThrows(IllegalArgumentException.class, () -> new TopologyHashLevel(null, false));
    }
}
