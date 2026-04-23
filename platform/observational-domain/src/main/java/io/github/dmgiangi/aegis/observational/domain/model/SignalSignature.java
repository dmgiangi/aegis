package io.github.dmgiangi.aegis.observational.domain.model;

import org.jspecify.annotations.Nullable;

public record SignalSignature(
        SignatureTopology topology,
        InteractionType interactionType,
        DeviationType deviationType,
        @Nullable String hash) {

    public SignalSignature {
        ModelSupport.requireNonNull(topology, "topology");
        ModelSupport.requireNonNull(interactionType, "interactionType");
        ModelSupport.requireNonNull(deviationType, "deviationType");
        ModelSupport.normalizeOptionalNonBlank(hash, "hash");
    }
}
