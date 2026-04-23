package io.github.dmgiangi.aegis.observational.signature.generation.internal;

import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import org.jspecify.annotations.Nullable;

public record SynthesizedFocus(
    FocusType focusType, @Nullable String logicalNodeId, @Nullable String logicalEdgeId) {

  public SynthesizedFocus {
    focusType = GenerationSupport.requireNonNull(focusType, "focusType");
    logicalNodeId = normalize(logicalNodeId);
    logicalEdgeId = normalize(logicalEdgeId);

    boolean hasNode = logicalNodeId != null;
    boolean hasEdge = logicalEdgeId != null;
    if (hasNode == hasEdge) {
      throw new IllegalArgumentException("exactly one synthesized focus target must be present");
    }
    if (focusType == FocusType.RESOURCE && !hasNode) {
      throw new IllegalArgumentException("resource focus requires logicalNodeId");
    }
    if (focusType == FocusType.RELATION && !hasEdge) {
      throw new IllegalArgumentException("relation focus requires logicalEdgeId");
    }
  }

  private static @Nullable String normalize(@Nullable String value) {
    return value == null ? null : GenerationSupport.requireNonBlank(value, "focusTarget");
  }
}
