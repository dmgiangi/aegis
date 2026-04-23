package io.github.dmgiangi.aegis.observational.domain.model;

public record DeviationType(String value) {

    public DeviationType {
        ModelSupport.requireNonBlank(value, "deviationType");
    }
}
