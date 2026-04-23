package io.github.dmgiangi.aegis.observational.domain.model;

public record TopologyHash(String value) {

    public TopologyHash {
        ModelSupport.requireNonBlank(value, "topologyHash");
    }
}
