package io.github.dmgiangi.aegis.observational.domain.model;

@FunctionalInterface
public interface IngestionPolicy {

    IngestionVerdict evaluate(TelemetrySignal telemetrySignal);
}
