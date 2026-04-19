package io.github.dmgiangi.aegis.observational.domain.model;

import java.time.Instant;


public record LogReference(
    String logRefId,
    Instant observedAt,
    String sourceLocator
) {

    public LogReference {
        logRefId = ModelSupport.requireNonBlank(logRefId, "logRefId");
        observedAt = ModelSupport.requireNonNull(observedAt, "observedAt");
        sourceLocator = ModelSupport.requireNonBlank(sourceLocator, "sourceLocator");
    }
}
