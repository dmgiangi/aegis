package io.github.dmgiangi.aegis.observational.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public record ObservedTopologySlice(
        TopologyFocus focus, List<ObservedResource> resources, List<ObservedRelation> relations) {

    public ObservedTopologySlice {
        ModelSupport.requireNonNull(focus, "focus");
        resources = ModelSupport.immutableList(resources);
        relations = ModelSupport.immutableList(relations);

        if (resources.isEmpty()) {
            throw new IllegalArgumentException("resources must not be empty");
        }
        ModelSupport.requireDistinct(resources, ObservedResource::resourceId, "resources");
        ModelSupport.requireDistinct(relations, ObservedRelation::relationId, "relations");

        final var resourceIds =
                resources.stream().map(ObservedResource::resourceId).collect(Collectors.toUnmodifiableSet());
        final var relationIds =
                relations.stream().map(ObservedRelation::relationId).collect(Collectors.toUnmodifiableSet());

        if (FocusType.RESOURCE.equals(focus.focusType()) && !resourceIds.contains(focus.resourceId())) {
            throw new IllegalArgumentException("resource focus must belong to the emitted slice");
        }
        if (FocusType.RELATION.equals(focus.focusType()) && !relationIds.contains(focus.relationId())) {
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
