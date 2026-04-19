package io.github.dmgiangi.aegis.observational.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TopologyFocusTest {

    @Test
    void shouldAcceptResourceFocus() {
        assertDoesNotThrow(
            () -> new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null)
        );
    }

    @Test
    void shouldAcceptRelationFocus() {
        assertDoesNotThrow(
            () -> new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1"))
        );
    }

    @Test
    void shouldRejectMissingFocusTarget() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new TopologyFocus(FocusType.RESOURCE, null, null)
        );
    }

    @Test
    void shouldRejectMultipleFocusTargets() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new TopologyFocus(
                FocusType.RESOURCE,
                new ResourceId("resource-1"),
                new RelationId("relation-1")
            )
        );
    }

    @Test
    void shouldRejectMismatchedResourceFocus() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new TopologyFocus(FocusType.RESOURCE, null, new RelationId("relation-1"))
        );
    }

    @Test
    void shouldRejectMismatchedRelationFocus() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new TopologyFocus(FocusType.RELATION, new ResourceId("resource-1"), null)
        );
    }
}
