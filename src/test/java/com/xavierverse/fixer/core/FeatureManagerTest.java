package com.xavierverse.fixer.core;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeatureManagerTest {
    private final FeatureRegistry registry = new FeatureRegistry(
            new TestFeature("alpha", "XVF-901", true, true, true),
            new TestFeature("beta", "XVF-902", false, true, true));
    private final FeatureManager manager = new FeatureManager(registry);

    @Test
    void togglesAreImmediateIndependentAndIdempotent() {
        assertTrue(manager.isEnabled("alpha"));
        assertFalse(manager.isEnabled("beta"));
        assertTrue(manager.setEnabled("alpha", false));
        assertFalse(manager.isEnabled("alpha"));
        assertFalse(manager.setEnabled("alpha", false));
        assertTrue(manager.setEnabled("beta", true));
        assertFalse(manager.isEnabled("alpha"));
        assertTrue(manager.isEnabled("beta"));
        assertTrue(manager.setEnabled("alpha", true));
        assertTrue(manager.isEnabled("alpha"));
        assertTrue(manager.isEnabled("beta"));
    }

    @Test
    void startupAndReloadKeepExplicitFalseAndFillMissingDefaults() {
        var initial = new FeatureManager(registry, Map.of("alpha", false));
        assertEquals(Map.of("alpha", false, "beta", false), initial.snapshot());
        initial.applyConfiguration(Map.of("beta", true));
        assertEquals(Map.of("alpha", true, "beta", true), initial.snapshot());
        initial.applyConfiguration(Map.of("alpha", false));
        assertEquals(Map.of("alpha", false, "beta", false), initial.snapshot());
    }

    @Test
    void snapshotsAreImmutableAndDetachedFromCaller() {
        var before = manager.snapshot();
        var input = new HashMap<>(Map.of("alpha", false));
        manager.applyConfiguration(input);
        input.put("alpha", true);
        assertFalse(manager.isEnabled("alpha"));
        assertTrue(before.get("alpha"));
        assertThrows(UnsupportedOperationException.class, () -> manager.snapshot().put("beta", true));
    }

    @Test
    void rejectsUnknownFeaturesWithoutRegisteringThem() {
        var before = manager.snapshot();
        assertThrows(IllegalArgumentException.class, () -> manager.isEnabled("missing"));
        assertThrows(IllegalArgumentException.class, () -> manager.setEnabled("missing", true));
        assertThrows(IllegalArgumentException.class,
                () -> manager.applyConfiguration(Map.of("alpha", false, "missing", true)));
        assertSame(before, manager.snapshot());
        assertTrue(manager.registry().find("missing").isEmpty());
    }

    @Test
    void missingBooleanRejectsWholeConfiguration() {
        var before = manager.snapshot();
        var invalid = new HashMap<>(Map.of("alpha", false));
        invalid.put("beta", null);
        assertThrows(IllegalArgumentException.class, () -> manager.applyConfiguration(invalid));
        assertSame(before, manager.snapshot());
    }

    @Test
    void toggleAndReloadCapabilitiesAreSeparateAndReloadIsAtomic() {
        var features = new FeatureRegistry(
                new TestFeature("reload_only", "XVF-903", false, false, true),
                new TestFeature("toggle_only", "XVF-904", false, true, false));
        var runtime = new FeatureManager(features, Map.of("toggle_only", true));
        assertTrue(runtime.isEnabled("toggle_only"));
        assertThrows(IllegalStateException.class, () -> runtime.setEnabled("reload_only", true));
        var before = runtime.snapshot();
        assertThrows(IllegalStateException.class,
                () -> runtime.applyConfiguration(Map.of("reload_only", true, "toggle_only", false)));
        assertSame(before, runtime.snapshot());
        runtime.applyConfiguration(Map.of("reload_only", true, "toggle_only", true));
        assertTrue(runtime.isEnabled("reload_only"));
        assertTrue(runtime.setEnabled("toggle_only", false));
        assertFalse(runtime.isEnabled("toggle_only"));
    }
}
