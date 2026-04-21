package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SignatureTopologyTest {

  @Test
  void shouldAcceptMissingOptionalWlHash2() {
    assertDoesNotThrow(
        () ->
            new SignatureTopology(
                new TopologyHash("wl0"),
                new TopologyHashLevel(new TopologyHash("wl1"), false),
                null));
  }

  @Test
  void shouldPreserveDistinctionBetweenMissingAndDegradedWlHash2() {
    SignatureTopology withoutExtendedDepth =
        new SignatureTopology(
            new TopologyHash("wl0"), new TopologyHashLevel(new TopologyHash("wl1"), false), null);

    SignatureTopology withDegradedExtendedDepth =
        new SignatureTopology(
            new TopologyHash("wl0"),
            new TopologyHashLevel(new TopologyHash("wl1"), false),
            new TopologyHashLevel(new TopologyHash("wl2"), true));

    assertNull(withoutExtendedDepth.wlHash2());
    assertNotNull(withDegradedExtendedDepth.wlHash2());
    assertTrue(withDegradedExtendedDepth.wlHash2().containsStructuralNull());
  }

  @Test
  @SuppressWarnings("NullAway")
  void shouldRejectNullWlHash0() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SignatureTopology(
                null, new TopologyHashLevel(new TopologyHash("wl1"), false), null));
  }

  @Test
  @SuppressWarnings("NullAway")
  void shouldRejectNullWlHash1() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new SignatureTopology(new TopologyHash("wl0"), null, null));
  }
}
