package io.github.dmgiangi.aegis.observational.signature.generation.version;

import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationVersion;

public final class ConstantSignatureGenerationVersionProvider implements SignatureGenerationVersionProvider {

    private final SignatureGenerationVersion signatureGenerationVersion;

    public ConstantSignatureGenerationVersionProvider(final SignatureGenerationVersion signatureGenerationVersion) {
        this.signatureGenerationVersion = signatureGenerationVersion;
    }

    @Override
    public SignatureGenerationVersion currentVersion() {
        return signatureGenerationVersion;
    }
}
