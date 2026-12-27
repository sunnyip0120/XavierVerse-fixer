package com.xavierverse.fixer.feature.farmland;

import com.xavierverse.fixer.core.Feature;
import com.xavierverse.fixer.core.FeatureCategory;

public final class FarmlandProtection implements Feature {
    public static final String ID = "farmland_protection";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String code() {
        return "XVF-001";
    }

    @Override
    public String name() {
        return "Farmland Protection";
    }

    @Override
    public String description() {
        return "Prevents players from trampling farmland without changing fall damage.";
    }

    @Override
    public FeatureCategory category() {
        return FeatureCategory.BLOCK_MECHANICS;
    }

    @Override
    public String introducedVersion() {
        return "1.0.0";
    }

    @Override
    public boolean defaultEnabled() {
        return true;
    }

    @Override
    public boolean supportsHotToggle() {
        return true;
    }

    @Override
    public boolean supportsHotReload() {
        return true;
    }
}
