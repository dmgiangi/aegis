package io.github.dmgiangi.aegis.observational.domain.model;

public record ResourceId(String value) {

    public ResourceId {
        ModelSupport.requireNonBlank(value, "resourceId");
    }
}
