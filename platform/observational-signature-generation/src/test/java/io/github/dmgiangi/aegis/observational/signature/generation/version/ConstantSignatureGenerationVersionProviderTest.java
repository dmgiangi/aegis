package io.github.dmgiangi.aegis.observational.signature.generation.version;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationVersion;
import org.junit.jupiter.api.Test;

class ConstantSignatureGenerationVersionProviderTest {

    @Test
    void shouldReturnConfiguredVersion() {
        ConstantSignatureGenerationVersionProvider provider =
                new ConstantSignatureGenerationVersionProvider(SignatureGenerationVersion.V1);

        assertEquals(SignatureGenerationVersion.V1, provider.currentVersion());
    }
}
