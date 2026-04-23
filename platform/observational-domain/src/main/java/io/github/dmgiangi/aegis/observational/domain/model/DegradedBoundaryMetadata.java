package io.github.dmgiangi.aegis.observational.domain.model;

public record DegradedBoundaryMetadata(String boundaryKind, String closureReason, String topologicalCoordinate) {

    public DegradedBoundaryMetadata {
        ModelSupport.requireNonBlank(boundaryKind, "boundaryKind");
        ModelSupport.requireNonBlank(closureReason, "closureReason");
        ModelSupport.requireNonBlank(topologicalCoordinate, "topologicalCoordinate");
    }
}
