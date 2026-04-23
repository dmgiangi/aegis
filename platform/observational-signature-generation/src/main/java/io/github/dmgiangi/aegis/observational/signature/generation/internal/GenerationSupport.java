package io.github.dmgiangi.aegis.observational.signature.generation.internal;

import org.jspecify.annotations.Nullable;

public final class GenerationSupport {

    private GenerationSupport() {}

    public static String requireNonBlank(final @Nullable String value, final String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public static <T> T requireNonNull(final @Nullable T value, final String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        return value;
    }
}
