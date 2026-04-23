package io.github.dmgiangi.aegis.observational.signature.generation.model;

import io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport;
import org.jspecify.annotations.Nullable;

public record LogicalEdge(
        String logicalEdgeId,
        String logicalRelationType,
        @Nullable String sourceLogicalNodeId,
        @Nullable String targetLogicalNodeId,
        boolean degraded) {

    public LogicalEdge {
        logicalEdgeId = GenerationSupport.requireNonBlank(logicalEdgeId, "logicalEdgeId");
        logicalRelationType = GenerationSupport.requireNonBlank(logicalRelationType, "logicalRelationType");
        sourceLogicalNodeId = normalizeEndpoint(sourceLogicalNodeId, "sourceLogicalNodeId");
        targetLogicalNodeId = normalizeEndpoint(targetLogicalNodeId, "targetLogicalNodeId");

        if (sourceLogicalNodeId == null && targetLogicalNodeId == null) {
            throw new IllegalArgumentException("logical edge must retain at least one endpoint");
        }
        if (!degraded && (sourceLogicalNodeId == null || targetLogicalNodeId == null)) {
            throw new IllegalArgumentException("non-degraded logical edge requires both endpoints");
        }
    }

    private static @Nullable String normalizeEndpoint(final @Nullable String value, final String fieldName) {
        if (value == null) {
            return null;
        }
        return GenerationSupport.requireNonBlank(value, fieldName);
    }
}
