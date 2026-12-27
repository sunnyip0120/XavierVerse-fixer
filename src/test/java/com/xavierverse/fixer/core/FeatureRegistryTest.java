package com.xavierverse.fixer.core;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FeatureRegistryTest {
    private final Feature first = new TestFeature("test_z", "XVF-901", true, true, false);
    private final Feature second = new TestFeature("test_a", "XVF-902", false, false, true);

    @Test
    void emptyRegistryHasNoPlaceholderFeatures() {
        var registry = new FeatureRegistry();
        assertTrue(registry.all().isEmpty());
        assertTrue(registry.ids().isEmpty());
        assertTrue(registry.find("unknown").isEmpty());
    }

    @Test
    void lookupPreservesAllMetadataAndRegistrationOrder() {
        var registry = new FeatureRegistry(first, second);
        assertEquals(List.of("test_z", "test_a"), List.copyOf(registry.ids()));
        assertEquals(List.of("test_z", "test_a"), registry.all().stream().map(Feature::id).toList());
        Feature found = registry.find("test_z").orElseThrow();
        assertEquals(first.id(), found.id());
        assertEquals(first.code(), found.code());
        assertEquals(first.name(), found.name());
        assertEquals(first.description(), found.description());
        assertEquals(first.category(), found.category());
        assertEquals(first.introducedVersion(), found.introducedVersion());
        assertTrue(found.defaultEnabled());
        assertTrue(found.supportsHotToggle());
        assertFalse(found.supportsHotReload());
        assertThrows(UnsupportedOperationException.class, () -> registry.ids().remove(first.id()));
        assertThrows(UnsupportedOperationException.class, () -> registry.all().clear());
    }

    @Test
    void rejectsDuplicateIdsAndCodesIndependently() {
        Feature sameId = new TestFeature(first.id(), second.code(), false, true, true);
        Feature sameCode = new TestFeature(second.id(), first.code(), false, true, true);
        assertThrows(IllegalArgumentException.class, () -> new FeatureRegistry(first, sameId));
        assertThrows(IllegalArgumentException.class, () -> new FeatureRegistry(first, sameCode));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Upper", "_test", "test_", "test__flag", "test flag", "test-flag", "flag_v2"})
    void rejectsInvalidIds(String id) {
        assertFalse(FeatureRegistry.isValidId(id));
        var feature = new TestFeature(id, first.code(), false, true, true);
        assertThrows(IllegalArgumentException.class, () -> new FeatureRegistry(feature));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"XVF-000", "XVF-01", "xvf-001", "XVF-1000", "XVF-ABC"})
    void rejectsInvalidCodes(String code) {
        var feature = new TestFeature(first.id(), code, false, true, true);
        assertThrows(IllegalArgumentException.class, () -> new FeatureRegistry(feature));
    }
}
