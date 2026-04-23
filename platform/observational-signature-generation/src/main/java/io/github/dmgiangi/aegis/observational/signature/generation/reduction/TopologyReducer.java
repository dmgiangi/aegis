package io.github.dmgiangi.aegis.observational.signature.generation.reduction;

import io.github.dmgiangi.aegis.observational.signature.generation.internal.ReducedTopology;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.SynthesizedLogicalTopology;

public interface TopologyReducer {

  ReducedTopology reduce(SynthesizedLogicalTopology topology);
}
