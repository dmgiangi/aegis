package io.github.dmgiangi.aegis.observational.signature.generation.identity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.dmgiangi.aegis.observational.domain.model.DegradedBoundaryMetadata;
import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedRelation;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedResource;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedTopologySlice;
import io.github.dmgiangi.aegis.observational.domain.model.RelationId;
import io.github.dmgiangi.aegis.observational.domain.model.ResourceId;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DefaultLogicalIdentitySynthesizerTest {

    private final DefaultLogicalIdentitySynthesizer synthesizer = new DefaultLogicalIdentitySynthesizer();

    @Test
    void shouldSynthesizeResourceFocusedTopology() {
        var synthesized = synthesizer.synthesize(resourceFocusedInput());

        assertEquals(FocusType.RESOURCE, synthesized.focus().focusType());
        assertEquals("SERVICE:resource-1", synthesized.focus().logicalId());
        assertEquals(2, synthesized.nodes().size());
        assertEquals(1, synthesized.edges().size());
        assertTrue(synthesized.nodes().stream()
                .anyMatch(node -> node.focal() && node.logicalNodeId().equals("SERVICE:resource-1")));
    }

    @Test
    void shouldSynthesizeRelationFocusedTopology() {
        var synthesized = synthesizer.synthesize(relationFocusedInput());

        assertEquals(FocusType.RELATION, synthesized.focus().focusType());
        assertEquals("RELATION:relation-1", synthesized.focus().logicalId());
        assertTrue(synthesized.nodes().stream().noneMatch(node -> node.focal()));
    }

    @Test
    void shouldPreserveEdgeEndpointsThroughLogicalIds() {
        var synthesized = synthesizer.synthesize(resourceFocusedInput());
        var edge = synthesized.edges().getFirst();

        assertEquals("SERVICE:resource-1", edge.sourceLogicalNodeId());
        assertEquals("DATABASE:resource-2", edge.targetLogicalNodeId());
        assertEquals("RELATION:relation-1", edge.logicalEdgeId());
    }

    @Test
    void shouldMarkEdgeAsDegradedWhenObservedRelationIsDegraded() {
        var synthesized = synthesizer.synthesize(degradedRelationInput());
        var edge = synthesized.edges().getFirst();

        assertTrue(edge.degraded());
        assertEquals("RELATION:relation-1", edge.logicalEdgeId());
        assertNotNull(edge.sourceLogicalNodeId());
        assertNull(edge.targetLogicalNodeId());
    }

    @Test
    void shouldProduceDeterministicLogicalIdsForEqualInput() {
        var first = synthesizer.synthesize(resourceFocusedInput());
        var second = synthesizer.synthesize(resourceFocusedInput());

        assertEquals(first, second);
    }

    private static SignatureGenerationInput resourceFocusedInput() {
        return new SignatureGenerationInput(
                new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                        List.of(observedResource("resource-1", "SERVICE"), observedResource("resource-2", "DATABASE")),
                        List.of(completeRelation())));
    }

    private static SignatureGenerationInput relationFocusedInput() {
        return new SignatureGenerationInput(
                new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1")),
                new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1")),
                        List.of(observedResource("resource-1", "SERVICE"), observedResource("resource-2", "DATABASE")),
                        List.of(completeRelation())));
    }

    private static SignatureGenerationInput degradedRelationInput() {
        return new SignatureGenerationInput(
                new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1")),
                new ObservedTopologySlice(
                        new TopologyFocus(FocusType.RELATION, null, new RelationId("relation-1")),
                        List.of(observedResource("resource-1", "SERVICE")),
                        List.of(new ObservedRelation(
                                new RelationId("relation-1"),
                                "CALLS",
                                new ResourceId("resource-1"),
                                null,
                                Map.of(),
                                new DegradedBoundaryMetadata("DOWNSTREAM", "TRUNCATED", "focus/downstream")))));
    }

    private static ObservedResource observedResource(final String id, final String type) {
        return new ObservedResource(
                new ResourceId(id), type, null, Map.of(), List.of(), List.of(), List.of(), List.of());
    }

    private static ObservedRelation completeRelation() {
        return new ObservedRelation(
                new RelationId("relation-1"),
                "CALLS",
                new ResourceId("resource-1"),
                new ResourceId("resource-2"),
                Map.of(),
                null);
    }
}
