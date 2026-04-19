package io.github.dmgiangi.aegis.observational.domain.model;

public record ResourceId(String value) {

    public ResourceId {
        value = ModelSupport.requireNonBlank(value, "resourceId");
    }
}
