package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ObservedTopologySliceTest {

    @Test
    void shouldAcceptResourceFocusBelongingToSlice() {
        ObservedResource resource = resource("resource-1");

        assertDoesNotThrow(() -> new ObservedTopologySlice(
                new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                List.of(resource),
                List.of()));
    }

    @Test
    void shouldAcceptRelationFocusBelongingToSlice() {
        ObservedRelation relation = relation("relation-1");

        assertDoesNotThrow(() -> new ObservedTopologySlice(
                new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1")),
                List.of(resource("resource-1")),
                List.of(relation)));
    }

    @Test
    void shouldRejectEmptyResources() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1")),
                        List.of(),
                        List.of(relation("relation-1"))));
    }

    @Test
    void shouldRejectResourceFocusOutsideSlice() {
        ObservedResource resource = resource("resource-1");

        assertThrows(
                IllegalArgumentException.class,
                () -> new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-2"), null),
                        List.of(resource),
                        List.of()));
    }

    @Test
    void shouldRejectRelationFocusOutsideSlice() {
        ObservedRelation relation = relation("relation-1");

        assertThrows(
                IllegalArgumentException.class,
                () -> new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-2")),
                        List.of(resource("resource-1")),
                        List.of(relation)));
    }

    @Test
    void shouldRejectDuplicateResourceIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                        List.of(resource("resource-1"), resource("resource-1")),
                        List.of()));
    }

    @Test
    void shouldRejectDuplicateRelationIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                        List.of(resource("resource-1")),
                        List.of(relation("relation-1"), relation("relation-1"))));
    }

    @Test
    void shouldRejectNullResourceElement() {
        List<ObservedResource> resources = new ArrayList<>();
        resources.add(resource("resource-1"));
        resources.add(null);

        assertThrows(
                NullPointerException.class,
                () -> new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                        resources,
                        List.of()));
    }

    @Test
    void shouldRejectNullRelationElement() {
        List<ObservedRelation> relations = new ArrayList<>();
        relations.add(relation("relation-1"));
        relations.add(null);

        assertThrows(
                NullPointerException.class,
                () -> new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                        List.of(resource("resource-1")),
                        relations));
    }

    @Test
    void shouldDefensivelyCopyCollections() {
        List<ObservedResource> resources = new ArrayList<>();
        resources.add(resource("resource-1"));
        List<ObservedRelation> relations = new ArrayList<>();
        relations.add(relation("relation-1"));

        ObservedTopologySlice slice = new ObservedTopologySlice(
                new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null), resources, relations);

        resources.add(resource("resource-2"));
        relations.clear();

        assertEquals(1, slice.resources().size());
        assertEquals(1, slice.relations().size());
        assertThrows(
                UnsupportedOperationException.class, () -> slice.resources().add(resource("x")));
        assertThrows(
                UnsupportedOperationException.class, () -> slice.relations().clear());
    }

    private static ObservedResource resource(final String id) {
        return new ObservedResource(
                new ResourceId(id), "SERVICE", null, Map.of(), List.of(), List.of(), List.of(), List.of());
    }

    private static ObservedRelation relation(final String id) {
        return new ObservedRelation(
                new RelationId(id),
                "CALLS",
                new ResourceId("resource-a"),
                new ResourceId("resource-b"),
                Map.of(),
                null);
    }
}
