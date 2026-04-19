package io.github.dmgiangi.aegis.observational.domain.model;

import org.jspecify.annotations.Nullable;

public record SignalSignature(
    SignatureTopology topology,
    InteractionType interactionType,
    DeviationType deviationType,
    @Nullable String hash
) {

    public SignalSignature {
        topology = ModelSupport.requireNonNull(topology, "topology");
        interactionType = ModelSupport.requireNonNull(interactionType, "interactionType");
        deviationType = ModelSupport.requireNonNull(deviationType, "deviationType");
    }
}
