package io.github.dmgiangi.aegis.observational.domain.model;

public record DegradedBoundaryMetadata(
    String boundaryKind,
    String closureReason,
    String topologicalCoordinate
) {

    public DegradedBoundaryMetadata {
        boundaryKind = ModelSupport.requireNonBlank(boundaryKind, "boundaryKind");
        closureReason = ModelSupport.requireNonBlank(closureReason, "closureReason");
        topologicalCoordinate = ModelSupport.requireNonBlank(topologicalCoordinate, "topologicalCoordinate");
    }
}
