package io.github.dmgiangi.aegis.observational.signature.generation;

import io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport;

public record SignatureGenerationVersion(String value) {

    public static final SignatureGenerationVersion V1 = new SignatureGenerationVersion("v1");

    public SignatureGenerationVersion {
        GenerationSupport.requireNonBlank(value, "signatureGenerationVersion");
    }
}
