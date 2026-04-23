package io.github.dmgiangi.aegis.observational.signature.generation.identity;

import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.SynthesizedLogicalTopology;

public interface LogicalIdentitySynthesizer {

  SynthesizedLogicalTopology synthesize(SignatureGenerationInput input);
}
