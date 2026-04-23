package io.github.dmgiangi.aegis.observational.signature.generation.version;

import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationVersion;

public interface SignatureGenerationVersionProvider {

    SignatureGenerationVersion currentVersion();
}
