package io.github.dmgiangi.aegis.observational.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public record ObservedTopologySlice(
    TopologyFocus focus, List<ObservedResource> resources, List<ObservedRelation> relations) {

  public ObservedTopologySlice {
    focus = ModelSupport.requireNonNull(focus, "focus");
    resources = ModelSupport.immutableList(resources);
    relations = ModelSupport.immutableList(relations);

    final var resourceIds =
        resources.stream()
            .map(ObservedResource::resourceId)
            .collect(Collectors.toUnmodifiableSet());
    final var relationIds =
        relations.stream()
            .map(ObservedRelation::relationId)
            .collect(Collectors.toUnmodifiableSet());

    if (focus.focusType() == FocusType.RESOURCE && !resourceIds.contains(focus.resourceId())) {
      throw new IllegalArgumentException("resource focus must belong to the emitted slice");
    }
    if (focus.focusType() == FocusType.RELATION && !relationIds.contains(focus.relationId())) {
      throw new IllegalArgumentException("relation focus must belong to the emitted slice");
    }
  }

  @Override
  public List<ObservedResource> resources() {
    return Collections.unmodifiableList(resources);
  }

  @Override
  public List<ObservedRelation> relations() {
    return Collections.unmodifiableList(relations);
  }
}
