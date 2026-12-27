package com.xavierverse.fixer.core;

public record TestFeature(String id, String code, boolean defaultEnabled, boolean supportsHotToggle,
                   boolean supportsHotReload) implements Feature {
    @Override
    public String name() {
        return "Test " + id;
    }

    @Override
    public String description() {
        return "Test fixture";
    }

    @Override
    public FeatureCategory category() {
        return FeatureCategory.BLOCK_MECHANICS;
    }

    @Override
    public String introducedVersion() {
        return "1.0.0";
    }
}
