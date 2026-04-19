package io.github.dmgiangi.aegis.observational.domain.model;

public record RelationId(String value) {

    public RelationId {
        value = ModelSupport.requireNonBlank(value, "relationId");
    }
}
