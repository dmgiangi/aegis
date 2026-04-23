package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ObservedResourceTest {

    @Test
    void shouldAcceptCanonicalResourceShape() {
        assertDoesNotThrow(() -> new ObservedResource(
                new ResourceId("resource-1"),
                "SERVICE",
                "checkout",
                Map.of("tier", "backend"),
                List.of(new RelationId("relation-1")),
                List.of(new MetricReference("metric-1", "http.errors", Instant.now(), "m:1")),
                List.of(new SpanReference(
                        "span-ref-1", "trace-1", "span-1", "parent-1", "SERVER", Instant.now(), "s:1")),
                List.of(new LogReference("log-1", Instant.now(), "l:1"))));
    }

    @Test
    void shouldRejectBlankDisplayNameWhenPresent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ObservedResource(
                        new ResourceId("resource-1"),
                        "SERVICE",
                        " ",
                        Map.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of()));
    }

    @Test
    void shouldRejectDuplicateAdjacentRelationIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ObservedResource(
                        new ResourceId("resource-1"),
                        "SERVICE",
                        null,
                        Map.of(),
                        List.of(new RelationId("relation-1"), new RelationId("relation-1")),
                        List.of(),
                        List.of(),
                        List.of()));
    }

    @Test
    void shouldRejectNullAdjacentRelationId() {
        List<RelationId> adjacentRelationIds = new ArrayList<>();
        adjacentRelationIds.add(new RelationId("relation-1"));
        adjacentRelationIds.add(null);

        assertThrows(
                NullPointerException.class,
                () -> new ObservedResource(
                        new ResourceId("resource-1"),
                        "SERVICE",
                        null,
                        Map.of(),
                        adjacentRelationIds,
                        List.of(),
                        List.of(),
                        List.of()));
    }

    @Test
    void shouldRejectNullReferenceElements() {
        List<MetricReference> metricReferences = new ArrayList<>();
        metricReferences.add(new MetricReference("metric-1", "k", Instant.now(), "m:1"));
        metricReferences.add(null);

        assertThrows(
                NullPointerException.class,
                () -> new ObservedResource(
                        new ResourceId("resource-1"),
                        "SERVICE",
                        null,
                        Map.of(),
                        List.of(),
                        metricReferences,
                        List.of(),
                        List.of()));
    }

    @Test
    void shouldDefensivelyCopyCollectionsAndAttributes() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("tier", "backend");
        List<RelationId> adjacentRelationIds = new ArrayList<>();
        adjacentRelationIds.add(new RelationId("relation-1"));

        ObservedResource resource = new ObservedResource(
                new ResourceId("resource-1"),
                "SERVICE",
                null,
                attributes,
                adjacentRelationIds,
                List.of(),
                List.of(),
                List.of());

        attributes.put("team", "payments");
        adjacentRelationIds.add(new RelationId("relation-2"));

        assertEquals(1, resource.attributes().size());
        assertEquals(1, resource.adjacentRelationIds().size());
        assertThrows(
                UnsupportedOperationException.class, () -> resource.attributes().put("x", "y"));
        assertThrows(
                UnsupportedOperationException.class,
                () -> resource.adjacentRelationIds().add(new RelationId("relation-3")));
    }
}
