package io.github.dmgiangi.aegis.observational.signature.generation.semantic;

import io.github.dmgiangi.aegis.observational.domain.model.InteractionType;
import io.github.dmgiangi.aegis.observational.signature.generation.SignatureGenerationInput;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.ReducedTopology;

public interface InteractionTypeDeriver {

  InteractionType derive(SignatureGenerationInput input, ReducedTopology topology);
}
