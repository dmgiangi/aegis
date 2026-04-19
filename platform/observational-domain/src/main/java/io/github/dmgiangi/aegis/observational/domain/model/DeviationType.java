package io.github.dmgiangi.aegis.observational.domain.model;

public record DeviationType(String value) {

    public DeviationType {
        value = ModelSupport.requireNonBlank(value, "deviationType");
    }
}
