package io.github.dmgiangi.aegis.observational.signature.generation;

import io.github.dmgiangi.aegis.observational.domain.model.SignalSignature;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport;

public record SignatureGenerationResult(
        SignalSignature signalSignature, SignatureGenerationVersion signatureGenerationVersion) {

    public SignatureGenerationResult {
        GenerationSupport.requireNonNull(signalSignature, "signalSignature");
        GenerationSupport.requireNonNull(signatureGenerationVersion, "signatureGenerationVersion");
    }
}
