package io.github.dmgiangi.aegis.observational.signature.generation.reduction;

import static io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport.requireNonNull;

import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalEdge;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalNode;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalTopology;
import io.github.dmgiangi.aegis.observational.signature.generation.model.ReductionCategory;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public final class DefaultTopologyReducer implements TopologyReducer {

    @Override
    public LogicalTopology reduce(final LogicalTopology topology) {
        requireNonNull(topology, "topology");

        final Set<String> collapsedNodeIds = topology.nodes().stream()
                .filter(this::shouldCollapse)
                .map(LogicalNode::logicalNodeId)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        if (collapsedNodeIds.isEmpty()) {
            return topology;
        }

        final List<LogicalNode> retainedNodes = topology.nodes().stream()
                .filter(node -> !collapsedNodeIds.contains(node.logicalNodeId()))
                .toList();

        final List<LogicalEdge> retainedEdges = new ArrayList<>();
        final Map<String, LogicalEdge> composedEdgesById = new LinkedHashMap<>();

        for (LogicalEdge edge : topology.edges()) {
            if (!touchesCollapsedNode(edge, collapsedNodeIds)) {
                retainedEdges.add(edge);
            }
        }

        for (String collapsedNodeId : collapsedNodeIds) {
            final List<LogicalEdge> incomingEdges = topology.edges().stream()
                    .filter(edge -> collapsedNodeId.equals(edge.targetLogicalNodeId()))
                    .toList();
            final List<LogicalEdge> outgoingEdges = topology.edges().stream()
                    .filter(edge -> collapsedNodeId.equals(edge.sourceLogicalNodeId()))
                    .toList();

            for (LogicalEdge incomingEdge : incomingEdges) {
                for (LogicalEdge outgoingEdge : outgoingEdges) {
                    final LogicalEdge composedEdge = composeEdge(incomingEdge, outgoingEdge);
                    if (composedEdge != null) {
                        composedEdgesById.putIfAbsent(composedEdge.logicalEdgeId(), composedEdge);
                    }
                }
            }
        }

        retainedEdges.addAll(composedEdgesById.values());
        final LogicalFocus reducedFocus = reduceFocus(topology.focus(), retainedEdges);

        return new LogicalTopology(reducedFocus, retainedNodes, retainedEdges);
    }

    private boolean shouldCollapse(final LogicalNode node) {
        return node.reductionCategory() == ReductionCategory.SIDECAR_PROXY && !node.focal();
    }

    private boolean touchesCollapsedNode(final LogicalEdge edge, final Set<String> collapsedNodeIds) {
        return (edge.sourceLogicalNodeId() != null && collapsedNodeIds.contains(edge.sourceLogicalNodeId()))
                || (edge.targetLogicalNodeId() != null && collapsedNodeIds.contains(edge.targetLogicalNodeId()));
    }

    private LogicalFocus reduceFocus(final LogicalFocus focus, final List<LogicalEdge> reducedEdges) {
        if (focus.focusType() == FocusType.RESOURCE) {
            return focus;
        }
        final boolean retained =
                reducedEdges.stream().anyMatch(edge -> edge.logicalEdgeId().equals(focus.logicalId()));
        if (retained) {
            return focus;
        }

        final List<LogicalEdge> replacementEdges = reducedEdges.stream()
                .filter(edge -> edge.logicalEdgeId().contains(focus.logicalId()))
                .toList();
        if (replacementEdges.size() == 1) {
            return new LogicalFocus(
                    FocusType.RELATION, replacementEdges.getFirst().logicalEdgeId());
        }
        return focus;
    }

    private @Nullable LogicalEdge composeEdge(final LogicalEdge incomingEdge, final LogicalEdge outgoingEdge) {
        final String sourceLogicalNodeId = incomingEdge.sourceLogicalNodeId();
        final String targetLogicalNodeId = outgoingEdge.targetLogicalNodeId();
        if (sourceLogicalNodeId == null && targetLogicalNodeId == null) {
            return null;
        }

        return new LogicalEdge(
                "REDUCED:%s|%s".formatted(incomingEdge.logicalEdgeId(), outgoingEdge.logicalEdgeId()),
                composeRelationType(incomingEdge, outgoingEdge),
                sourceLogicalNodeId,
                targetLogicalNodeId,
                incomingEdge.degraded() || outgoingEdge.degraded());
    }

    private String composeRelationType(final LogicalEdge incomingEdge, final LogicalEdge outgoingEdge) {
        if (incomingEdge.logicalRelationType().equals(outgoingEdge.logicalRelationType())) {
            return incomingEdge.logicalRelationType();
        }
        return "%s|%s".formatted(incomingEdge.logicalRelationType(), outgoingEdge.logicalRelationType());
    }
}
