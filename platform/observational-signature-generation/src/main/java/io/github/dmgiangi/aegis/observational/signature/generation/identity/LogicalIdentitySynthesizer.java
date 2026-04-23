package io.github.dmgiangi.aegis.observational.signature.generation.identity;

import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalTopology;

public interface LogicalIdentitySynthesizer {

    LogicalTopology synthesize(SignatureGenerationInput input);
}
