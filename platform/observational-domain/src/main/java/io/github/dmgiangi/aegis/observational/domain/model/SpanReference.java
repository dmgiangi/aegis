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
        String sourceLocator) {

    public SpanReference {
        ModelSupport.requireNonBlank(spanRefId, "spanRefId");
        ModelSupport.requireNonBlank(traceId, "traceId");
        ModelSupport.requireNonBlank(spanId, "spanId");
        ModelSupport.normalizeOptionalNonBlank(parentSpanId, "parentSpanId");
        ModelSupport.normalizeOptionalNonBlank(spanKind, "spanKind");
        ModelSupport.requireNonNull(observedAt, "observedAt");
        ModelSupport.requireNonBlank(sourceLocator, "sourceLocator");
    }
}
