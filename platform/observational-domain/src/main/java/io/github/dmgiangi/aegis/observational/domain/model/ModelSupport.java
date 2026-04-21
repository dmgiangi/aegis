package io.github.dmgiangi.aegis.observational.domain.model;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

final class ModelSupport {

  private ModelSupport() {}

  static String requireNonBlank(String value, String fieldName) {
    if (value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
    return value;
  }

  static @Nullable String normalizeOptionalNonBlank(@Nullable String value, String fieldName) {
    if (value == null) {
      return null;
    }
    return requireNonBlank(value, fieldName);
  }

  static <T> T requireNonNull(@Nullable T value, String fieldName) {
    if (value == null) {
      throw new IllegalArgumentException(fieldName + " must not be null");
    }
    return value;
  }

  static <T> List<T> immutableList(List<T> values) {
    return List.copyOf(values);
  }

  static <K, V> Map<K, V> immutableMap(Map<K, V> values) {
    return Map.copyOf(values);
  }

  static <T, K> void requireDistinct(
      List<T> values, Function<T, K> keyExtractor, String fieldName) {
    final var distinctCount = values.stream().map(keyExtractor).distinct().count();
    if (distinctCount != values.size()) {
      throw new IllegalArgumentException(fieldName + " must not contain duplicate values");
    }
  }
}
