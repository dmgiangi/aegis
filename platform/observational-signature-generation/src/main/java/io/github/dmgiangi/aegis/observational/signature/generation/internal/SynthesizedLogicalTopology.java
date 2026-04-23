package io.github.dmgiangi.aegis.observational.signature.generation.internal;

import static io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport.requireNonNull;

import java.util.List;

public record SynthesizedLogicalTopology(
    SynthesizedFocus focus, List<SynthesizedNode> nodes, List<SynthesizedEdge> edges) {

  public SynthesizedLogicalTopology {
    focus = requireNonNull(focus, "focus");
    nodes = List.copyOf(requireNonNull(nodes, "nodes"));
    edges = List.copyOf(requireNonNull(edges, "edges"));
  }
}
