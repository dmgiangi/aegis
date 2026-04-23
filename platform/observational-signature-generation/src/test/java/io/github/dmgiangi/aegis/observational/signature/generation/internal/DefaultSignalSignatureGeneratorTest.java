package io.github.dmgiangi.aegis.observational.signature.generation.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.github.dmgiangi.aegis.observational.domain.model.DeviationType;
import io.github.dmgiangi.aegis.observational.domain.model.FocusType;
import io.github.dmgiangi.aegis.observational.domain.model.InteractionType;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedResource;
import io.github.dmgiangi.aegis.observational.domain.model.ObservedTopologySlice;
import io.github.dmgiangi.aegis.observational.domain.model.ResourceId;
import io.github.dmgiangi.aegis.observational.domain.model.SignatureTopology;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyFocus;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyHash;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyHashLevel;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationVersion;
import io.github.dmgiangi.aegis.observational.signature.generation.hashing.TopologyHasher;
import io.github.dmgiangi.aegis.observational.signature.generation.identity.DefaultLogicalIdentitySynthesizer;
import io.github.dmgiangi.aegis.observational.signature.generation.reduction.TopologyReducer;
import io.github.dmgiangi.aegis.observational.signature.generation.semantic.DeviationTypeDeriver;
import io.github.dmgiangi.aegis.observational.signature.generation.semantic.InteractionTypeDeriver;
import io.github.dmgiangi.aegis.observational.signature.generation.version.ConstantSignatureGenerationVersionProvider;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DefaultSignalSignatureGeneratorTest {

    @Test
    void shouldAssembleSignatureGenerationResultFromStageSeams() {
        SignatureGenerationInput input = new SignatureGenerationInput(
                new TopologyFocus(FocusType.RESOURCE, new ResourceId("resource-1"), null), observedTopologySlice());

        var logicalIdentitySynthesizer = new DefaultLogicalIdentitySynthesizer();
        TopologyReducer topologyReducer = topology -> topology;
        TopologyHasher topologyHasher = ignored -> new SignatureTopology(
                new TopologyHash("wl0"), new TopologyHashLevel(new TopologyHash("wl1"), false), null);
        InteractionTypeDeriver interactionTypeDeriver =
                (ignoredInput, ignoredTopology) -> new InteractionType("HTTP_SERVER");
        DeviationTypeDeriver deviationTypeDeriver =
                (ignoredInput, ignoredTopology) -> new DeviationType("FAULT_TIMEOUT");

        DefaultSignalSignatureGenerator generator = new DefaultSignalSignatureGenerator(
                logicalIdentitySynthesizer,
                topologyReducer,
                topologyHasher,
                interactionTypeDeriver,
                deviationTypeDeriver,
                new ConstantSignatureGenerationVersionProvider(SignatureGenerationVersion.V1));

        var result = generator.generate(input);

        assertNotNull(result.signalSignature());
        assertEquals("HTTP_SERVER", result.signalSignature().interactionType().value());
        assertEquals("FAULT_TIMEOUT", result.signalSignature().deviationType().value());
        assertEquals(SignatureGenerationVersion.V1, result.signatureGenerationVersion());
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
}
