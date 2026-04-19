package io.github.dmgiangi.aegis.observational.domain.model;

import org.jspecify.annotations.Nullable;

public record SignatureTopology(
    TopologyHash wlHash0,
    TopologyHashLevel wlHash1,
    @Nullable TopologyHashLevel wlHash2
) {

    public SignatureTopology {
        wlHash0 = ModelSupport.requireNonNull(wlHash0, "wlHash0");
        wlHash1 = ModelSupport.requireNonNull(wlHash1, "wlHash1");
    }
}
