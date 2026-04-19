package io.github.dmgiangi.aegis.observational.domain.model;

import org.jspecify.annotations.Nullable;

public record TopologyFocus(
    FocusType focusType,
    @Nullable ResourceId resourceId,
    @Nullable RelationId relationId
) {

    public TopologyFocus {
        focusType = ModelSupport.requireNonNull(focusType, "focusType");
        boolean hasResource = resourceId != null;
        boolean hasRelation = relationId != null;
        if (hasResource == hasRelation) {
            throw new IllegalArgumentException("exactly one focus target must be present");
        }
        if (focusType == FocusType.RESOURCE && !hasResource) {
            throw new IllegalArgumentException("resource focus requires resourceId");
        }
        if (focusType == FocusType.RELATION && !hasRelation) {
            throw new IllegalArgumentException("relation focus requires relationId");
        }
    }
}
