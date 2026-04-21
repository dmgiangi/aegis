package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class SpanReferenceTest {

  @Test
  void shouldAcceptOptionalFieldsWhenAbsent() {
    assertDoesNotThrow(
        () ->
            new SpanReference(
                "span-ref-1", "trace-1", "span-1", null, null, Instant.now(), "source:1"));
  }

  @Test
  void shouldRejectBlankParentSpanIdWhenPresent() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SpanReference(
                "span-ref-1", "trace-1", "span-1", " ", null, Instant.now(), "source:1"));
  }

  @Test
  void shouldRejectBlankSpanKindWhenPresent() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SpanReference(
                "span-ref-1", "trace-1", "span-1", null, " ", Instant.now(), "source:1"));
  }
}
