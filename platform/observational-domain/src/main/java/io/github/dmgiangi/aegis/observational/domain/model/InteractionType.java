package io.github.dmgiangi.aegis.observational.domain.model;

public record InteractionType(String value) {

    public InteractionType {
        value = ModelSupport.requireNonBlank(value, "interactionType");
    }
}
