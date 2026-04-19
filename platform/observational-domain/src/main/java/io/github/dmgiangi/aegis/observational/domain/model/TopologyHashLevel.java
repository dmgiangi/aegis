package io.github.dmgiangi.aegis.observational.domain.model;

public record TopologyHashLevel(
    TopologyHash hash,
    boolean containsStructuralNull
) {

    public TopologyHashLevel {
        ModelSupport.requireNonNull(hash, "hash");
    }
}
