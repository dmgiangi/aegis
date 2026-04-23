package io.github.dmgiangi.aegis.observational.signature.generation.internal;

import static io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport.requireNonNull;

import io.github.dmgiangi.aegis.observational.domain.model.SignalSignature;
import io.github.dmgiangi.aegis.observational.signature.generation.SignalSignatureGenerator;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationResult;
import io.github.dmgiangi.aegis.observational.signature.generation.hashing.TopologyHasher;
import io.github.dmgiangi.aegis.observational.signature.generation.identity.LogicalIdentitySynthesizer;
import io.github.dmgiangi.aegis.observational.signature.generation.reduction.TopologyReducer;
import io.github.dmgiangi.aegis.observational.signature.generation.semantic.DeviationTypeDeriver;
import io.github.dmgiangi.aegis.observational.signature.generation.semantic.InteractionTypeDeriver;
import io.github.dmgiangi.aegis.observational.signature.generation.version.SignatureGenerationVersionProvider;

public final class DefaultSignalSignatureGenerator implements SignalSignatureGenerator {

    private final LogicalIdentitySynthesizer logicalIdentitySynthesizer;
    private final TopologyReducer topologyReducer;
    private final TopologyHasher topologyHasher;
    private final InteractionTypeDeriver interactionTypeDeriver;
    private final DeviationTypeDeriver deviationTypeDeriver;
    private final SignatureGenerationVersionProvider signatureGenerationVersionProvider;

    public DefaultSignalSignatureGenerator(
            final LogicalIdentitySynthesizer logicalIdentitySynthesizer,
            final TopologyReducer topologyReducer,
            final TopologyHasher topologyHasher,
            final InteractionTypeDeriver interactionTypeDeriver,
            final DeviationTypeDeriver deviationTypeDeriver,
            final SignatureGenerationVersionProvider signatureGenerationVersionProvider) {
        this.logicalIdentitySynthesizer = requireNonNull(logicalIdentitySynthesizer, "logicalIdentitySynthesizer");
        this.topologyReducer = requireNonNull(topologyReducer, "topologyReducer");
        this.topologyHasher = requireNonNull(topologyHasher, "topologyHasher");
        this.interactionTypeDeriver = requireNonNull(interactionTypeDeriver, "interactionTypeDeriver");
        this.deviationTypeDeriver = requireNonNull(deviationTypeDeriver, "deviationTypeDeriver");
        this.signatureGenerationVersionProvider =
                requireNonNull(signatureGenerationVersionProvider, "signatureGenerationVersionProvider");
    }

    @Override
    public SignatureGenerationResult generate(final SignatureGenerationInput input) {
        requireNonNull(input, "input");

        final var logicalTopology = logicalIdentitySynthesizer.synthesize(input);
        final var reducedLogicalTopology = topologyReducer.reduce(logicalTopology);
        final var signatureTopology = topologyHasher.hash(reducedLogicalTopology);
        final var interactionType = interactionTypeDeriver.derive(input, reducedLogicalTopology);
        final var deviationType = deviationTypeDeriver.derive(input, reducedLogicalTopology);
        final var signatureGenerationVersion = signatureGenerationVersionProvider.currentVersion();

        final var signalSignature = new SignalSignature(signatureTopology, interactionType, deviationType, null);

        return new SignatureGenerationResult(signalSignature, signatureGenerationVersion);
    }
}
