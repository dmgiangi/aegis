package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class IngestionPolicyTest {

    @Test
    void shouldEvaluateTelemetrySignalToVerdict() {
        TelemetrySignal telemetrySignal = new TelemetrySignal() {};
        IngestionPolicy policy = ignored -> IngestionVerdict.PROMOTED_FOCAL;

        assertEquals(IngestionVerdict.PROMOTED_FOCAL, policy.evaluate(telemetrySignal));
    }
}
