package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ObservedRelationTest {

  @Test
  void shouldAcceptTwoSidedRelationWithoutDegradedMetadata() {
    assertDoesNotThrow(
        () ->
            new ObservedRelation(
                new RelationId("relation-1"),
                "CALLS",
                new ResourceId("resource-a"),
                new ResourceId("resource-b"),
                Map.of(),
                null));
  }

  @Test
  void shouldAcceptOneSidedRelationWithDegradedMetadata() {
    assertDoesNotThrow(
        () ->
            new ObservedRelation(
                new RelationId("relation-1"),
                "CALLS",
                new ResourceId("resource-a"),
                null,
                Map.of(),
                new DegradedBoundaryMetadata("DOWNSTREAM", "TRUNCATED", "focus/downstream")));
  }

  @Test
  void shouldRejectRelationWithoutEndpoints() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new ObservedRelation(
                new RelationId("relation-1"), "CALLS", null, null, Map.of(), null));
  }

  @Test
  void shouldRejectOneSidedRelationWithoutDegradedMetadata() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new ObservedRelation(
                new RelationId("relation-1"),
                "CALLS",
                new ResourceId("resource-a"),
                null,
                Map.of(),
                null));
  }

  @Test
  void shouldRejectDegradedMetadataOnTwoSidedRelation() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new ObservedRelation(
                new RelationId("relation-1"),
                "CALLS",
                new ResourceId("resource-a"),
                new ResourceId("resource-b"),
                Map.of(),
                new DegradedBoundaryMetadata("DOWNSTREAM", "TRUNCATED", "focus/downstream")));
  }
}
