package io.github.dmgiangi.aegis.observational.domain.model;

import java.time.Instant;

public record LogReference(String logRefId, Instant observedAt, String sourceLocator) {

    public LogReference {
        ModelSupport.requireNonBlank(logRefId, "logRefId");
        ModelSupport.requireNonNull(observedAt, "observedAt");
        ModelSupport.requireNonBlank(sourceLocator, "sourceLocator");
    }
}
