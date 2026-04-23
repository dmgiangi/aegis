package io.github.dmgiangi.aegis.observational.signature.generation;

import io.github.dmgiangi.aegis.observational.domain.model.ObservedTopologySlice;
import io.github.dmgiangi.aegis.observational.domain.model.TopologyFocus;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport;

public record SignatureGenerationInput(TopologyFocus focus, ObservedTopologySlice observedTopologySlice) {

    public SignatureGenerationInput {
        GenerationSupport.requireNonNull(focus, "focus");
        GenerationSupport.requireNonNull(observedTopologySlice, "observedTopologySlice");
    }
}
