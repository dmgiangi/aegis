package io.github.dmgiangi.aegis.observational.domain.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ModelSupportTest {

    @Test
    void requireNonBlankShouldReturnValueWhenNonBlank() {
        assertSame("value", ModelSupport.requireNonBlank("value", "field"));
    }

    @Test
    void requireNonBlankShouldRejectEmptyString() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> ModelSupport.requireNonBlank("", "field"));
        assertEquals("field must not be blank", ex.getMessage());
    }

    @Test
    void requireNonBlankShouldRejectWhitespaceOnlyString() {
        assertThrows(IllegalArgumentException.class, () -> ModelSupport.requireNonBlank("   ", "field"));
    }

    @Test
    void normalizeOptionalNonBlankShouldReturnNullWhenInputIsNull() {
        assertNull(ModelSupport.normalizeOptionalNonBlank(null, "field"));
    }

    @Test
    void normalizeOptionalNonBlankShouldReturnValueWhenNonBlank() {
        assertSame("value", ModelSupport.normalizeOptionalNonBlank("value", "field"));
    }

    @Test
    void normalizeOptionalNonBlankShouldRejectBlankString() {
        assertThrows(IllegalArgumentException.class, () -> ModelSupport.normalizeOptionalNonBlank(" ", "field"));
    }

    @Test
    void requireNonNullShouldReturnValueWhenNonNull() {
        Object value = new Object();
        assertSame(value, ModelSupport.requireNonNull(value, "field"));
    }

    @Test
    void requireNonNullShouldRejectNullWithDescriptiveMessage() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> ModelSupport.requireNonNull(null, "field"));
        assertEquals("field must not be null", ex.getMessage());
    }

    @Test
    void immutableListShouldReturnDefensiveCopy() {
        List<String> source = new ArrayList<>();
        source.add("a");
        List<String> copy = ModelSupport.immutableList(source);

        source.add("b");

        assertEquals(1, copy.size());
        assertEquals("a", copy.getFirst());
    }

    @Test
    void immutableListResultShouldRejectMutation() {
        List<String> copy = ModelSupport.immutableList(List.of("a"));

        assertThrows(UnsupportedOperationException.class, () -> copy.add("b"));
    }

    @Test
    void immutableMapShouldReturnDefensiveCopy() {
        Map<String, String> source = new HashMap<>();
        source.put("k", "v");
        Map<String, String> copy = ModelSupport.immutableMap(source);

        source.put("k2", "v2");

        assertEquals(1, copy.size());
        assertEquals("v", copy.get("k"));
    }

    @Test
    void immutableMapResultShouldRejectMutation() {
        Map<String, String> copy = ModelSupport.immutableMap(Map.of("k", "v"));

        assertThrows(UnsupportedOperationException.class, () -> copy.put("x", "y"));
    }

    @Test
    void requireDistinctShouldAcceptUniqueValues() {
        assertDoesNotThrow(() -> ModelSupport.requireDistinct(List.of("a", "b", "c"), s -> s, "field"));
    }

    @Test
    void requireDistinctShouldAcceptEmptyList() {
        assertDoesNotThrow(() -> ModelSupport.requireDistinct(List.of(), s -> s, "field"));
    }

    @Test
    void requireDistinctShouldRejectDuplicatesWithDescriptiveMessage() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () -> ModelSupport.requireDistinct(List.of("a", "a"), s -> s, "field"));
        assertEquals("field must not contain duplicate values", ex.getMessage());
    }

    @Test
    void requireDistinctShouldUseKeyExtractorForComparison() {
        record Pair(String key, int value) {}

        assertThrows(
                IllegalArgumentException.class,
                () -> ModelSupport.requireDistinct(List.of(new Pair("a", 1), new Pair("a", 2)), Pair::key, "field"));
    }
}
