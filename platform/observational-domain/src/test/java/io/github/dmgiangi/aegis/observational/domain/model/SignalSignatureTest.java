package io.github.dmgiangi.aegis.observational.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class SignalSignatureTest {

    @Test
    void shouldAcceptCanonicalV1Shape() {
        SignatureTopology topology = new SignatureTopology(
            new TopologyHash("wl0"),
            new TopologyHashLevel(new TopologyHash("wl1"), false),
            new TopologyHashLevel(new TopologyHash("wl2"), true)
        );

        assertDoesNotThrow(() -> new SignalSignature(
            topology,
            new InteractionType("HTTP_SERVER"),
            new DeviationType("FAULT_TIMEOUT"),
            null
        ));
    }
}
