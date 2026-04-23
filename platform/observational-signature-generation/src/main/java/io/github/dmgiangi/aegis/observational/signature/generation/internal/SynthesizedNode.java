package io.github.dmgiangi.aegis.observational.signature.generation.internal;

public record SynthesizedNode(String logicalNodeId, String logicalKind, boolean focal) {

  public SynthesizedNode {
    logicalNodeId = GenerationSupport.requireNonBlank(logicalNodeId, "logicalNodeId");
    logicalKind = GenerationSupport.requireNonBlank(logicalKind, "logicalKind");
  }
}
