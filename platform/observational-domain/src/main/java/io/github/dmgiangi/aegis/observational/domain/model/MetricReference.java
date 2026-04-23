package io.github.dmgiangi.aegis.observational.domain.model;

import java.time.Instant;

public record MetricReference(String metricRefId, String metricKey, Instant observedAt, String sourceLocator) {

    public MetricReference {
        ModelSupport.requireNonBlank(metricRefId, "metricRefId");
        ModelSupport.requireNonBlank(metricKey, "metricKey");
        ModelSupport.requireNonNull(observedAt, "observedAt");
        ModelSupport.requireNonBlank(sourceLocator, "sourceLocator");
    }
}
