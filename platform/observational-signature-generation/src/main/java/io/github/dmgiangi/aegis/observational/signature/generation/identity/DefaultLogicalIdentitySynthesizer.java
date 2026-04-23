package io.github.dmgiangi.aegis.observational.signature.generation.identity;

import static io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport.requireNonNull;

import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedRelation;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedResource;
import io.github.dmgiangi.aegis.observational.domain.model.ResourceId;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalEdge;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalNode;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalTopology;
import io.github.dmgiangi.aegis.observational.signature.generation.model.ReductionCategory;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

public final class DefaultLogicalIdentitySynthesizer implements LogicalIdentitySynthesizer {

    @Override
    public LogicalTopology synthesize(final SignatureGenerationInput input) {
        requireNonNull(input, "input");

        final var focus = synthesizeLogicalFocus(input);
        final var resourceTypesById = indexResourceTypes(input);
        final var nodes = synthesizeLogicalNodes(input, focus);
        final var edges = synthesizeLogicalEdges(input, resourceTypesById);

        return new LogicalTopology(focus, nodes, edges);
    }

    private Map<String, String> indexResourceTypes(final SignatureGenerationInput input) {
        return input.observedTopologySlice().resources().stream()
                .collect(Collectors.toUnmodifiableMap(
                        resource -> resource.resourceId().value(), ObservedResource::resourceType));
    }

    private List<LogicalNode> synthesizeLogicalNodes(final SignatureGenerationInput input, final LogicalFocus focus) {
        return input.observedTopologySlice().resources().stream()
                .map(resource -> synthesizeLogicalNode(resource, focus))
                .toList();
    }

    private List<LogicalEdge> synthesizeLogicalEdges(
            final SignatureGenerationInput input, final Map<String, String> resourceTypesById) {
        return input.observedTopologySlice().relations().stream()
                .map(relation -> synthesizeLogicalEdge(relation, resourceTypesById))
                .toList();
    }

    private LogicalNode synthesizeLogicalNode(final ObservedResource resource, final LogicalFocus focus) {
        final var logicalNodeId = synthesizeLogicalNodeId(resource);
        final var isResource = FocusType.RESOURCE.equals(focus.focusType());
        final var isFocusNode = logicalNodeId.equals(focus.logicalId());
        final var isFocal = isResource && isFocusNode;
        return new LogicalNode(logicalNodeId, resource.resourceType(), classifyReductionCategory(resource), isFocal);
    }

    private ReductionCategory classifyReductionCategory(final ObservedResource resource) {
        requireNonNull(resource, "resource");
        return ReductionCategory.NONE;
    }

    private LogicalEdge synthesizeLogicalEdge(
            final ObservedRelation relation, final Map<String, String> resourceTypesById) {
        final var sourceLogicalNodeId = synthesizeEndpointLogicalNodeId(relation.sourceResourceId(), resourceTypesById);
        final var targetLogicalNodeId = synthesizeEndpointLogicalNodeId(relation.targetResourceId(), resourceTypesById);
        final var isDegraded = relation.degradedBoundaryMetadata() != null;

        return new LogicalEdge(
                synthesizeLogicalEdgeId(relation),
                relation.relationType(),
                sourceLogicalNodeId,
                targetLogicalNodeId,
                isDegraded);
    }

    private @Nullable String synthesizeEndpointLogicalNodeId(
            final @Nullable ResourceId resourceId, final Map<String, String> resourceTypesById) {
        if (resourceId == null) {
            return null;
        }
        final var rawResourceId = resourceId.value();
        final var resourceType = resourceTypesById.getOrDefault(rawResourceId, "RESOURCE");
        return synthesizeLogicalNodeId(rawResourceId, resourceType);
    }

    private LogicalFocus synthesizeLogicalFocus(final SignatureGenerationInput input) {
        final var focus = input.focus();
        if (focus.focusType() == FocusType.RESOURCE) {
            return synthesizeResourceFocus(input, focus);
        } else {
            return synthesizeRelationFocus(focus);
        }
    }

    private LogicalFocus synthesizeRelationFocus(final TopologyFocus focus) {
        final var focusRelationId = requireNonNull(focus.relationId(), "focus.relationId");
        return new LogicalFocus(FocusType.RELATION, synthesizeLogicalEdgeId(focusRelationId.value()));
    }

    private LogicalFocus synthesizeResourceFocus(final SignatureGenerationInput input, final TopologyFocus focus) {
        final var focusResourceId = requireNonNull(focus.resourceId(), "focus.resourceId");
        final var focusedResource = input.observedTopologySlice().resources().stream()
                .filter(resource -> resource.resourceId().equals(focusResourceId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("focus resource must exist in observed topology slice"));
        return new LogicalFocus(FocusType.RESOURCE, synthesizeLogicalNodeId(focusedResource));
    }

    private String synthesizeLogicalNodeId(final ObservedResource resource) {
        return synthesizeLogicalNodeId(resource.resourceId().value(), resource.resourceType());
    }

    private String synthesizeLogicalNodeId(final String resourceId, final String resourceType) {
        return "%s:%s".formatted(resourceType, resourceId);
    }

    private String synthesizeLogicalEdgeId(final ObservedRelation relation) {
        return synthesizeLogicalEdgeId(relation.relationId().value());
    }

    private String synthesizeLogicalEdgeId(final String relationId) {
        return "RELATION:%s".formatted(relationId);
    }
}
