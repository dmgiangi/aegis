package io.github.dmgiangi.aegis.observational.signature.generation.hashing;

import io.github.dmgiangi.aegis.observational.domain.model.SignatureTopology;
import io.github.dmgiangi.aegis.observational.signature.generation.model.LogicalTopology;

public interface TopologyHasher {

    SignatureTopology hash(LogicalTopology topology);
}
