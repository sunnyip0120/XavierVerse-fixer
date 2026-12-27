package com.xavierverse.fixer.core;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/** 啟動時一次註冊全部功能，保留註冊順序供清單和 Tab 補全使用。 */
public final class FeatureRegistry {
    private static final Pattern ID = Pattern.compile("[a-z]+(?:_[a-z]+)*");
    private static final Pattern CODE = Pattern.compile("XVF-[0-9]{3}");

    private final Map<String, Feature> byId;

    public FeatureRegistry(Feature... features) {
        var entries = new LinkedHashMap<String, Feature>();
        var codes = new HashSet<String>();
        for (Feature source : features) {
            var feature = new Registration(Objects.requireNonNull(source, "feature"));
            if (entries.putIfAbsent(feature.id(), feature) != null) {
                throw new IllegalArgumentException("Duplicate feature ID: " + feature.id());
            }
            if (!codes.add(feature.code())) {
                throw new IllegalArgumentException("Duplicate feature code: " + feature.code());
            }
        }
        byId = Collections.unmodifiableMap(entries);
    }

    public static boolean isValidId(String id) {
        return id != null && ID.matcher(id).matches();
    }

    public Optional<Feature> find(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public Collection<Feature> all() {
        return byId.values();
    }

    public Set<String> ids() {
        return byId.keySet();
    }

    // 固定註冊當刻的資料，避免外部模組其後改動 ID 或預設值。
    private record Registration(String id, String code, String name, String description,
                                FeatureCategory category, String introducedVersion,
                                boolean defaultEnabled, boolean supportsHotToggle,
                                boolean supportsHotReload) implements Feature {
        Registration(Feature feature) {
            this(feature.id(), feature.code(), feature.name(), feature.description(),
                    feature.category(), feature.introducedVersion(), feature.defaultEnabled(),
                    feature.supportsHotToggle(), feature.supportsHotReload());
        }

        Registration {
            if (!isValidId(id)) {
                throw new IllegalArgumentException("Invalid feature ID: " + id);
            }
            if (code == null || !CODE.matcher(code).matches() || "XVF-000".equals(code)) {
                throw new IllegalArgumentException("Invalid feature code: " + code);
            }
            if (name == null || name.isBlank() || description == null || description.isBlank()
                    || category == null || introducedVersion == null || introducedVersion.isBlank()) {
                throw new IllegalArgumentException("Incomplete feature metadata: " + id);
            }
        }
    }
}
