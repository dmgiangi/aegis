package io.github.dmgiangi.aegis.observational.domain.model;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record OccurrenceTimeframe(
    Instant startedAt,
    @Nullable Instant endedAt,
    Instant detectedAt
) {

    public OccurrenceTimeframe {
        startedAt = ModelSupport.requireNonNull(startedAt, "startedAt");
        detectedAt = ModelSupport.requireNonNull(detectedAt, "detectedAt");
        if (endedAt != null && endedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("endedAt must not be before startedAt");
        }
        if (detectedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("detectedAt must not be before startedAt");
        }
    }
}
