package com.xavierverse.fixer.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** 寫入時整批替換不可變快照。遊戲事件只讀取當前快照，毋須上鎖。 */
public final class FeatureManager implements FeatureView {
    /** 所有狀態檢查通過後才執行。若儲存失敗，例外直接傳回，舊快照保持不變。 */
    @FunctionalInterface
    public interface BeforePublish<E extends Exception> {
        void run() throws E;
    }

    private final FeatureRegistry registry;
    private volatile Map<String, Boolean> states;

    public FeatureManager(FeatureRegistry registry) {
        this(registry, Map.of());
    }

    /** 啟動時可載入不支援熱重載的功能。只接收已註冊功能的開關。 */
    public FeatureManager(FeatureRegistry registry, Map<String, Boolean> initial) {
        this.registry = Objects.requireNonNull(registry, "registry");
        states = withDefaults(initial);
    }

    public FeatureRegistry registry() {
        return registry;
    }

    public boolean isEnabled(String id) {
        Boolean enabled = states.get(id);
        if (enabled == null) {
            throw unknown(id);
        }
        return enabled;
    }

    public Map<String, Boolean> snapshot() {
        return states;
    }

    /** 回傳是否有實際改動。重複操作不會替換快照。 */
    public boolean setEnabled(String id, boolean enabled) {
        return setEnabled(id, enabled, () -> {});
    }

    public synchronized <E extends Exception> boolean setEnabled(
            String id, boolean enabled, BeforePublish<E> commit) throws E {
        if (isEnabled(id) == enabled) {
            return false;
        }
        Feature feature = registry.find(id).orElseThrow();
        if (!feature.supportsHotToggle()) {
            throw new IllegalStateException("Hot toggle not supported: " + id);
        }
        var next = new HashMap<>(states);
        next.put(id, enabled);
        Map<String, Boolean> candidate = Map.copyOf(next);
        commit.run();
        states = candidate;
        return true;
    }

    /** 套用完整配置。缺少的功能使用預設值，任何一項不合法都維持舊快照。 */
    public void applyConfiguration(Map<String, Boolean> settings) {
        applyConfiguration(settings, () -> {});
    }

    public synchronized <E extends Exception> void applyConfiguration(
            Map<String, Boolean> settings, BeforePublish<E> commit) throws E {
        Map<String, Boolean> next = withDefaults(settings);
        for (Feature feature : registry.all()) {
            String id = feature.id();
            if (!feature.supportsHotReload() && isEnabled(id) != next.get(id)) {
                throw new IllegalStateException("Hot reload not supported: " + id);
            }
        }
        commit.run();
        states = next;
    }

    private Map<String, Boolean> withDefaults(Map<String, Boolean> settings) {
        var next = new HashMap<String, Boolean>();
        for (Feature feature : registry.all()) {
            next.put(feature.id(), feature.defaultEnabled());
        }
        for (var entry : settings.entrySet()) {
            String id = entry.getKey();
            if (!next.containsKey(id)) {
                throw unknown(id);
            }
            if (entry.getValue() == null) {
                throw new IllegalArgumentException("Missing enabled value: " + id);
            }
            next.put(id, entry.getValue());
        }
        return Map.copyOf(next);
    }

    private static IllegalArgumentException unknown(String id) {
        return new IllegalArgumentException("Unknown feature ID: " + id);
    }
}
