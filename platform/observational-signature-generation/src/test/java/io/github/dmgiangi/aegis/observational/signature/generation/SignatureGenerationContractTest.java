package io.github.dmgiangi.aegis.observational.signature.generation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.dmgiangi.aegis.observational.domain.model.DeviationType;
import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import io.github.dmgiangi.aegis.observational.domain.model.InteractionType;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedResource;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedTopologySlice;
import io.github.dmgiangi.aegis.observational.domain.model.ResourceId;
import io.github.dmgiangi.aegis.observational.domain.model.SignalSignature;
import io.github.dmgiangi.aegis.observational.domain.model.SignatureTopology;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyFocus;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyHash;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyHashLevel;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SignatureGenerationContractTest {

    @Test
    void shouldAcceptMinimalGenerationInput() {
        assertDoesNotThrow(() -> new SignatureGenerationInput(
                new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null), observedTopologySlice()));
    }

    @Test
    @SuppressWarnings("NullAway")
    void shouldRejectNullGenerationInputFields() {
        assertThrows(IllegalArgumentException.class, () -> new SignatureGenerationInput(null, observedTopologySlice()));
        assertThrows(
                IllegalArgumentException.class,
                () -> new SignatureGenerationInput(
                        new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null), null));
    }

    @Test
    void shouldAcceptGenerationResultWithVersionValueObject() {
        assertDoesNotThrow(() -> new SignatureGenerationResult(signalSignature(), SignatureGenerationVersion.V1));
    }

    @Test
    void shouldRejectBlankSignatureGenerationVersion() {
        assertThrows(IllegalArgumentException.class, () -> new SignatureGenerationVersion(" "));
    }

    private static ObservedTopologySlice observedTopologySlice() {
        return new ObservedTopologySlice(
                new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null),
                List.of(new ObservedResource(
                        new ResourceId("resource-1"),
                        "SERVICE",
                        null,
                        Map.of(),
                        List.of(),
                        List.of(),
                        List.of(),
                        List.of())),
                List.of());
    }

    private static SignalSignature signalSignature() {
        return new SignalSignature(
                new SignatureTopology(
                        new TopologyHash("wl0"), new TopologyHashLevel(new TopologyHash("wl1"), false), null),
                new InteractionType("HTTP_SERVER"),
                new DeviationType("FAULT_TIMEOUT"),
                null);
    }
}
