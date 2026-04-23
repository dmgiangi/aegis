package io.github.dmgiangi.aegis.observational.signature.generation.hashing;

import io.github.dmgiangi.aegis.observational.domain.model.SignatureTopology;
import io.github.dmgiangi.aegis.observational.signature.generation.internal.ReducedTopology;

public interface TopologyHasher {

  SignatureTopology hash(ReducedTopology topology);
}
