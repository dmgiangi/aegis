package io.github.dmgiangi.aegis.observational.signature.generation.model;

import io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport;

public record LogicalNode(
    String logicalNodeId, String logicalKind, LogicalNodeRole role, boolean focal) {

  public LogicalNode {
    logicalNodeId = GenerationSupport.requireNonBlank(logicalNodeId, "logicalNodeId");
    logicalKind = GenerationSupport.requireNonBlank(logicalKind, "logicalKind");
    role = GenerationSupport.requireNonNull(role, "role");
  }
}
