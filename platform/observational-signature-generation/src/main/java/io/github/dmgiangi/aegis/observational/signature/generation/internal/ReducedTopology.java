package io.github.dmgiangi.aegis.observational.signature.generation.internal;

public record ReducedTopology(SynthesizedLogicalTopology synthesizedLogicalTopology) {

  public ReducedTopology {
    GenerationSupport.requireNonNull(synthesizedLogicalTopology, "synthesizedLogicalTopology");
  }
}
