package io.github.dmgiangi.aegis.observational.signature.generation.identity;

import static io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport.requireNonNull;

import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedRelation;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedResource;
import io.github.dmgiangi.aegis.observational.domain.model.ResourceId;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.SynthesizedEdge;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.SynthesizedFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.SynthesizedLogicalTopology;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.SynthesizedNode;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

public final class DefaultLogicalIdentitySynthesizer implements LogicalIdentitySynthesizer {

  @Override
  public SynthesizedLogicalTopology synthesize(SignatureGenerationInput input) {
    requireNonNull(input, "input");

    final var focus = synthesizeFocus(input);
    final var resourceTypesById =
        input.observedTopologySlice().resources().stream()
            .collect(
                Collectors.toUnmodifiableMap(
                    resource -> resource.resourceId().value(), ObservedResource::resourceType));

    final var nodes =
        input.observedTopologySlice().resources().stream()
            .map(resource -> synthesizeNode(resource, focus))
            .toList();
    final var edges =
        input.observedTopologySlice().relations().stream()
            .map(relation -> synthesizeEdge(relation, resourceTypesById))
            .toList();

    return new SynthesizedLogicalTopology(focus, nodes, edges);
  }

  private SynthesizedNode synthesizeNode(ObservedResource resource, SynthesizedFocus focus) {
    final var logicalNodeId = synthesizeLogicalNodeId(resource);
    final var isResource = FocusType.RESOURCE.equals(focus.focusType());
    final var isFocusNode = logicalNodeId.equals(focus.logicalNodeId());
    final var isFocal = isResource && isFocusNode;
    return new SynthesizedNode(logicalNodeId, resource.resourceType(), isFocal);
  }

  private SynthesizedEdge synthesizeEdge(
      ObservedRelation relation, Map<String, String> resourceTypesById) {
    final var sourceLogicalNodeId =
        synthesizeEndpointLogicalNodeId(relation.sourceResourceId(), resourceTypesById);
    final var targetLogicalNodeId =
        synthesizeEndpointLogicalNodeId(relation.targetResourceId(), resourceTypesById);
    final var isDegraded = relation.degradedBoundaryMetadata() != null;

    return new SynthesizedEdge(
        synthesizeLogicalEdgeId(relation),
        relation.relationType(),
        sourceLogicalNodeId,
        targetLogicalNodeId,
        isDegraded);
  }

  private @Nullable String synthesizeEndpointLogicalNodeId(
      @Nullable ResourceId resourceId, Map<String, String> resourceTypesById) {
    if (resourceId == null) {
      return null;
    }
    final var rawResourceId = resourceId.value();
    final var resourceType = resourceTypesById.getOrDefault(rawResourceId, "RESOURCE");
    return synthesizeLogicalNodeId(rawResourceId, resourceType);
  }

  private SynthesizedFocus synthesizeFocus(SignatureGenerationInput input) {
    final var focus = input.focus();
    if (focus.focusType() == FocusType.RESOURCE) {
      return synthesizeFocusForResource(input, focus);
    } else {
      return synthesizeFocusForRelation(focus);
    }
  }

  private SynthesizedFocus synthesizeFocusForRelation(TopologyFocus focus) {
    final var focusRelationId = requireNonNull(focus.relationId(), "focus.relationId");
    return new SynthesizedFocus(
        FocusType.RELATION, null, synthesizeLogicalEdgeId(focusRelationId.value()));
  }

  private SynthesizedFocus synthesizeFocusForResource(
      SignatureGenerationInput input, TopologyFocus focus) {
    final var focusResourceId = requireNonNull(focus.resourceId(), "focus.resourceId");
    final var focusedResource =
        input.observedTopologySlice().resources().stream()
            .filter(resource -> resource.resourceId().equals(focusResourceId))
            .findFirst()
            .orElseThrow(
                () ->
                    new NoSuchElementException(
                        "focus resource must exist in observed topology slice"));
    return new SynthesizedFocus(FocusType.RESOURCE, synthesizeLogicalNodeId(focusedResource), null);
  }

  private String synthesizeLogicalNodeId(ObservedResource resource) {
    return synthesizeLogicalNodeId(resource.resourceId().value(), resource.resourceType());
  }

  private String synthesizeLogicalNodeId(String resourceId, String resourceType) {
    return "%s:%s".formatted(resourceType, resourceId);
  }

  private String synthesizeLogicalEdgeId(ObservedRelation relation) {
    return synthesizeLogicalEdgeId(relation.relationId().value());
  }

  private String synthesizeLogicalEdgeId(String relationId) {
    return "RELATION:%s".formatted(relationId);
  }
}
