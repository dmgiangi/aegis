package io.github.dmgiangi.aegis.observational.domain.model;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record SpanReference(
    String spanRefId,
    String traceId,
    String spanId,
    @Nullable String parentSpanId,
    @Nullable String spanKind,
    Instant observedAt,
    String sourceLocator
) {

    public SpanReference {
        spanRefId = ModelSupport.requireNonBlank(spanRefId, "spanRefId");
        traceId = ModelSupport.requireNonBlank(traceId, "traceId");
        spanId = ModelSupport.requireNonBlank(spanId, "spanId");
        observedAt = ModelSupport.requireNonNull(observedAt, "observedAt");
        sourceLocator = ModelSupport.requireNonBlank(sourceLocator, "sourceLocator");
    }
}
