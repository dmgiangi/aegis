package io.github.dmgiangi.aegis.observational.signature.generation.model;

import static io.github.dmgiangi.aegis.observational.signature.generation.internal.GenerationSupport.requireNonBlank;
import static java.util.Objects.requireNonNull;

import io.github.dmgiangi.aegis.observational.domain.model.FocusType;

public record LogicalFocus(FocusType focusType, String logicalId) {

    public LogicalFocus {
        requireNonNull(focusType, "focusType");
        logicalId = requireNonBlank(logicalId, "logicalId");
    }
}
