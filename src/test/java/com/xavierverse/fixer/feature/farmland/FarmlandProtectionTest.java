package com.xavierverse.fixer.feature.farmland;

import com.google.gson.JsonParser;
import com.xavierverse.fixer.config.ConfigManager;
import com.xavierverse.fixer.core.FeatureCategory;
import com.xavierverse.fixer.core.FeatureRegistry;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class FarmlandProtectionTest {
    private final FeatureRegistry registry = new FeatureRegistry(new FarmlandProtection());

    @Test
    void metadataMatchesXvf001() {
        var feature = registry.find("farmland_protection").orElseThrow();
        assertEquals("XVF-001", feature.code());
        assertEquals("Farmland Protection", feature.name());
        assertEquals(FeatureCategory.BLOCK_MECHANICS, feature.category());
        assertEquals("1.0.0", feature.introducedVersion());
        assertTrue(feature.defaultEnabled());
        assertTrue(feature.supportsHotToggle());
        assertTrue(feature.supportsHotReload());
    }

    @Test
    void upgradeAddsOnlyTheMissingEntry(@TempDir Path dir) throws IOException {
        var path = dir.resolve(ConfigManager.FILE_NAME);
        Files.writeString(path, """
                {"configVersion":1,"features":{},"custom":42}
                """);
        var config = new ConfigManager(dir, registry);
        assertTrue(config.features().isEnabled(FarmlandProtection.ID));
        assertEquals(JsonParser.parseString("""
                {"configVersion":1,"features":{"farmland_protection":{"enabled":true}},"custom":42}
                """), JsonParser.parseString(Files.readString(path)));
    }

    @Test
    void explicitFalseSurvivesStartupAndInvalidReload(@TempDir Path dir) throws IOException {
        var path = dir.resolve(ConfigManager.FILE_NAME);
        String disabled = """
                {"configVersion":1,"features":{"farmland_protection":{"enabled":false}}}
                """;
        Files.writeString(path, disabled);
        var config = new ConfigManager(dir, registry);
        var live = config.features();
        assertFalse(live.isEnabled(FarmlandProtection.ID));
        assertEquals(disabled, Files.readString(path));
        Files.writeString(path, disabled.replace("false", "0"));
        assertThrows(IOException.class, config::reload);
        assertFalse(live.isEnabled(FarmlandProtection.ID));
        Files.writeString(path, disabled.replace("false", "true"));
        config.reload();
        assertTrue(live.isEnabled(FarmlandProtection.ID));
    }
}
