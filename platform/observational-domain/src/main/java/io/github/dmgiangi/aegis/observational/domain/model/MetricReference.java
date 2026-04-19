package io.github.dmgiangi.aegis.observational.domain.model;

import java.time.Instant;


public record MetricReference(
    String metricRefId,
    String metricKey,
    Instant observedAt,
    String sourceLocator
) {

    public MetricReference {
        metricRefId = ModelSupport.requireNonBlank(metricRefId, "metricRefId");
        metricKey = ModelSupport.requireNonBlank(metricKey, "metricKey");
        observedAt = ModelSupport.requireNonNull(observedAt, "observedAt");
        sourceLocator = ModelSupport.requireNonBlank(sourceLocator, "sourceLocator");
    }
}
