package com.xavierverse.fixer.config;

import com.xavierverse.fixer.core.FeatureManager;
import com.xavierverse.fixer.core.FeatureRegistry;
import com.xavierverse.fixer.core.FeatureView;
import com.xavierverse.fixer.core.XVFLog;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Map;

public final class ConfigManager {
    public static final String FILE_NAME = "xavierverse-fixer.json";

    private final AtomicConfigFile file;
    private final FeatureManager features;
    // 上次成功載入的原文用於偵測外部編輯。null 表示原檔尚未通過驗證。
    private String loadedText;

    public ConfigManager(Path configDirectory, FeatureRegistry registry) {
        this(new AtomicConfigFile(configDirectory.resolve(FILE_NAME)), registry);
    }

    ConfigManager(AtomicConfigFile file, FeatureRegistry registry) {
        this.file = file;
        features = new FeatureManager(registry, loadAtStartup(registry));
    }

    public FeatureView features() {
        return features;
    }

    private Map<String, Boolean> loadAtStartup(FeatureRegistry registry) {
        try {
            String source;
            try {
                source = file.read();
            } catch (NoSuchFileException missing) {
                source = null;
            }
            ModConfig config = source == null
                    ? ModConfig.defaults(registry) : ModConfig.parse(source, registry);
            try {
                accept(source, config);
                XVFLog.info("Configuration {} at {}.", source == null ? "created" : "loaded", file.path());
            } catch (IOException failure) {
                XVFLog.warn("Cannot save {}. Using validated values in memory. Reload after repair.",
                        file.path(), failure);
            }
            return config.settings();
        } catch (IOException failure) {
            XVFLog.warn("Cannot load {}. Using defaults without modifying the file. Reload after repair.",
                    file.path(), failure);
            return Map.of();
        }
    }

    /** 先讀取、驗證，再由 FeatureManager 確認熱重載能力，最後才補檔及發布。 */
    public synchronized void reload() throws IOException {
        try {
            String source = file.read();
            ModConfig candidate = ModConfig.parse(source, features.registry());
            features.applyConfiguration(candidate.settings(), () -> accept(source, candidate));
            XVFLog.info("Configuration reloaded from {}.", file.path());
        } catch (IOException | IllegalStateException failure) {
            XVFLog.error("Reload failed for {}. Keeping the previous state.", file.path(), failure);
            throw failure;
        }
    }

    private void accept(String source, ModConfig config) throws IOException {
        if (source == null || config.supplemented()) {
            String updated = config.encode();
            file.write(source, updated);
            loadedText = updated;
        } else {
            loadedText = source;
        }
    }

    /** 回傳 false 表示狀態相同，未寫入檔案。 */
    public synchronized boolean setEnabled(String id, boolean enabled) throws IOException {
        try {
            return features.setEnabled(id, enabled, () -> {
                if (loadedText == null) {
                    throw new IOException("Configuration unavailable. Repair and reload before saving.");
                }
                ModConfig candidate = ModConfig.parse(loadedText, features.registry());
                String updated = candidate.encodeToggle(id, enabled);
                file.write(loadedText, updated);
                loadedText = updated;
            });
        } catch (IOException failure) {
            XVFLog.error("Cannot save {} to {}. Keeping the previous state.", id, file.path(), failure);
            throw failure;
        }
    }
}
