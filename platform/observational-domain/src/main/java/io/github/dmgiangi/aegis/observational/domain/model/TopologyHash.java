package io.github.dmgiangi.aegis.observational.domain.model;

public record TopologyHash(String value) {

    public TopologyHash {
        value = ModelSupport.requireNonBlank(value, "topologyHash");
    }
}
