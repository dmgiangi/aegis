package io.github.dmgiangi.aegis.observational.signature.generation.model;

import static io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport.requireNonNull;

import java.util.List;

public record LogicalTopology(LogicalFocus focus, List<LogicalNode> nodes, List<LogicalEdge> edges) {

    public LogicalTopology {
        requireNonNull(focus, "focus");
        nodes = List.copyOf(requireNonNull(nodes, "nodes"));
        edges = List.copyOf(requireNonNull(edges, "edges"));
    }
}
