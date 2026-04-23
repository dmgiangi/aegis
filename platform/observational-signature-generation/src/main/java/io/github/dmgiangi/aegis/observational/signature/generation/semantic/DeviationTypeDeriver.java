package io.github.dmgiangi.aegis.observational.signature.generation.semantic;

import io.github.dmgiangi.aegis.observational.domain.model.DeviationType;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.ReducedTopology;

public interface DeviationTypeDeriver {

  DeviationType derive(SignatureGenerationInput input, ReducedTopology topology);
}
