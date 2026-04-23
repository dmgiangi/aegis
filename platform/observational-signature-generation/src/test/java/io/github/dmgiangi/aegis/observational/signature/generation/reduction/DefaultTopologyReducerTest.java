package io.github.dmgiangi.aegis.observational.signature.generation.reduction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalEdge;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalNode;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalTopology;
import io.github.dmgiangi.aegis.observational.signature.generation.model.ReductionCategory;
import java.util.List;
import org.junit.jupiter.api.Test;

class DefaultTopologyReducerTest {

    private final DefaultTopologyReducer reducer = new DefaultTopologyReducer();

    @Test
    void shouldRetainTopologyWhenNoReducibleNodesExist() {
        LogicalTopology input = new LogicalTopology(
                new LogicalFocus(FocusType.RESOURCE, "SERVICE:a"),
                List.of(
                        new LogicalNode("SERVICE:a", "SERVICE", ReductionCategory.NONE, true),
                        new LogicalNode("DATABASE:b", "DATABASE", ReductionCategory.NONE, false)),
                List.of(new LogicalEdge("RELATION:r1", "CALLS", "SERVICE:a", "DATABASE:b", false)));

        LogicalTopology reduced = reducer.reduce(input);

        assertEquals(input, reduced);
    }

    @Test
    void shouldCollapseNonFocalSidecarAndPreserveConnectivity() {
        LogicalTopology input = new LogicalTopology(
                new LogicalFocus(FocusType.RESOURCE, "SERVICE:a"),
                List.of(
                        new LogicalNode("SERVICE:a", "SERVICE", ReductionCategory.NONE, true),
                        new LogicalNode("SIDECAR:proxy", "PROXY", ReductionCategory.SIDECAR_PROXY, false),
                        new LogicalNode("DATABASE:b", "DATABASE", ReductionCategory.NONE, false)),
                List.of(
                        new LogicalEdge("RELATION:r1", "CALLS", "SERVICE:a", "SIDECAR:proxy", false),
                        new LogicalEdge("RELATION:r2", "CALLS", "SIDECAR:proxy", "DATABASE:b", false)));

        LogicalTopology reduced = reducer.reduce(input);

        assertEquals(2, reduced.nodes().size());
        assertFalse(
                reduced.nodes().stream().anyMatch(node -> node.logicalNodeId().equals("SIDECAR:proxy")));
        assertEquals(1, reduced.edges().size());
        LogicalEdge edge = reduced.edges().getFirst();
        assertEquals("SERVICE:a", edge.sourceLogicalNodeId());
        assertEquals("DATABASE:b", edge.targetLogicalNodeId());
        assertEquals("CALLS", edge.logicalRelationType());
        assertEquals("REDUCED:RELATION:r1|RELATION:r2", edge.logicalEdgeId());
    }

    @Test
    void shouldNotCollapseFocalSidecar() {
        LogicalTopology input = new LogicalTopology(
                new LogicalFocus(FocusType.RESOURCE, "SIDECAR:proxy"),
                List.of(
                        new LogicalNode("SERVICE:a", "SERVICE", ReductionCategory.NONE, false),
                        new LogicalNode("SIDECAR:proxy", "PROXY", ReductionCategory.SIDECAR_PROXY, true),
                        new LogicalNode("DATABASE:b", "DATABASE", ReductionCategory.NONE, false)),
                List.of(
                        new LogicalEdge("RELATION:r1", "CALLS", "SERVICE:a", "SIDECAR:proxy", false),
                        new LogicalEdge("RELATION:r2", "CALLS", "SIDECAR:proxy", "DATABASE:b", false)));

        LogicalTopology reduced = reducer.reduce(input);

        assertEquals(input, reduced);
    }

    @Test
    void shouldRetainExplicitBoundaryRoles() {
        LogicalTopology input = new LogicalTopology(
                new LogicalFocus(FocusType.RESOURCE, "SERVICE:a"),
                List.of(
                        new LogicalNode("SERVICE:a", "SERVICE", ReductionCategory.NONE, true),
                        new LogicalNode("GW:x", "GATEWAY", ReductionCategory.API_GATEWAY, false),
                        new LogicalNode("LB:y", "LOAD_BALANCER", ReductionCategory.LOAD_BALANCER, false),
                        new LogicalNode("MB:z", "BROKER", ReductionCategory.MESSAGE_BROKER, false)),
                List.of(
                        new LogicalEdge("RELATION:r1", "CALLS", "SERVICE:a", "GW:x", false),
                        new LogicalEdge("RELATION:r2", "CALLS", "GW:x", "LB:y", false),
                        new LogicalEdge("RELATION:r3", "CALLS", "LB:y", "MB:z", false)));

        LogicalTopology reduced = reducer.reduce(input);

        assertEquals(4, reduced.nodes().size());
        assertTrue(
                reduced.nodes().stream().anyMatch(node -> node.reductionCategory() == ReductionCategory.API_GATEWAY));
        assertTrue(
                reduced.nodes().stream().anyMatch(node -> node.reductionCategory() == ReductionCategory.LOAD_BALANCER));
        assertTrue(reduced.nodes().stream()
                .anyMatch(node -> node.reductionCategory() == ReductionCategory.MESSAGE_BROKER));
    }
}
