package com.xavierverse.fixer.core;

/** 功能的固定規格。運行時的啟用狀態只由 FeatureManager 管理。 */
public interface Feature {
    String id();

    String code();

    String name();

    String description();

    FeatureCategory category();

    String introducedVersion();

    boolean defaultEnabled();

    boolean supportsHotToggle();

    boolean supportsHotReload();
}
