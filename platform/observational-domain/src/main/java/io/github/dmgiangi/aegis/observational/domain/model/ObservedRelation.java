package io.github.dmgiangi.aegis.observational.domain.model;

import java.util.Collections;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public record ObservedRelation(
        RelationId relationId,
        String relationType,
        @Nullable ResourceId sourceResourceId,
        @Nullable ResourceId targetResourceId,
        Map<String, Object> attributes,
        @Nullable DegradedBoundaryMetadata degradedBoundaryMetadata) {

    public ObservedRelation {
        ModelSupport.requireNonNull(relationId, "relationId");
        ModelSupport.requireNonBlank(relationType, "relationType");
        attributes = ModelSupport.immutableMap(attributes);

        boolean hasSource = sourceResourceId != null;
        boolean hasTarget = targetResourceId != null;
        if (!hasSource && !hasTarget) {
            throw new IllegalArgumentException("observedRelation must retain at least one endpoint");
        }
        if (hasSource != hasTarget && degradedBoundaryMetadata == null) {
            throw new IllegalArgumentException("one-sided relation requires degradedBoundaryMetadata");
        }
        if (hasSource && hasTarget && degradedBoundaryMetadata != null) {
            throw new IllegalArgumentException("two-sided relation must not carry degradedBoundaryMetadata");
        }
    }

    @Override
    public Map<String, Object> attributes() {
        return Collections.unmodifiableMap(attributes);
    }
}
