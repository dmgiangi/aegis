package io.github.dmgiangi.aegis.observational.signature.generation.reduction;

import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalTopology;

public interface TopologyReducer {

    LogicalTopology reduce(LogicalTopology topology);
}
