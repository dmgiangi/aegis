package io.github.dmgiangi.aegis.observational.domain.model;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ObservedTopologySliceTest {

    @Test
    void shouldAcceptResourceFocusBelongingToSlice() {
        ObservedResource resource = resource("resource-1");

        assertDoesNotThrow(() -> new ObservedTopologySlice(
            new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
            List.of(resource),
            List.of()
        ));
    }

    @Test
    void shouldRejectResourceFocusOutsideSlice() {
        ObservedResource resource = resource("resource-1");

        assertThrows(
            IllegalArgumentException.class,
            () -> new ObservedTopologySlice(
                new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-2"), null),
                List.of(resource),
                List.of()
            )
        );
    }

    @Test
    void shouldAcceptRelationFocusBelongingToSlice() {
        ObservedRelation relation = relation("relation-1");

        assertDoesNotThrow(() -> new ObservedTopologySlice(
            new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1")),
            List.of(),
            List.of(relation)
        ));
    }

    @Test
    void shouldRejectRelationFocusOutsideSlice() {
        ObservedRelation relation = relation("relation-1");

        assertThrows(
            IllegalArgumentException.class,
            () -> new ObservedTopologySlice(
                new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-2")),
                List.of(),
                List.of(relation)
            )
        );
    }

    private static ObservedResource resource(String id) {
        return new ObservedResource(
            new ResourceId(id),
            "SERVICE",
            null,
            Map.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of()
        );
    }

    private static ObservedRelation relation(String id) {
        return new ObservedRelation(
            new RelationId(id),
            "CALLS",
            new ResourceId("resource-a"),
            new ResourceId("resource-b"),
            Map.of(),
            null
        );
    }
}
