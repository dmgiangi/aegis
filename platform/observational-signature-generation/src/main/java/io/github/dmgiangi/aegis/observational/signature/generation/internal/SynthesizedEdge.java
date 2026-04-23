package io.github.dmgiangi.aegis.observational.signature.generation.internal;

import org.jspecify.annotations.Nullable;

public record SynthesizedEdge(
    String logicalEdgeId,
    String logicalRelationType,
    @Nullable String sourceLogicalNodeId,
    @Nullable String targetLogicalNodeId,
    boolean degraded) {

  public SynthesizedEdge {
    logicalEdgeId = GenerationSupport.requireNonBlank(logicalEdgeId, "logicalEdgeId");
    logicalRelationType =
        GenerationSupport.requireNonBlank(logicalRelationType, "logicalRelationType");
    sourceLogicalNodeId = normalizeEndpoint(sourceLogicalNodeId, "sourceLogicalNodeId");
    targetLogicalNodeId = normalizeEndpoint(targetLogicalNodeId, "targetLogicalNodeId");

    if (sourceLogicalNodeId == null && targetLogicalNodeId == null) {
      throw new IllegalArgumentException("synthesized edge must retain at least one endpoint");
    }
    if (!degraded && (sourceLogicalNodeId == null || targetLogicalNodeId == null)) {
      throw new IllegalArgumentException("non-degraded synthesized edge requires both endpoints");
    }
  }

  private static @Nullable String normalizeEndpoint(@Nullable String value, String fieldName) {
    if (value == null) {
      return null;
    }
    return GenerationSupport.requireNonBlank(value, fieldName);
  }
}
