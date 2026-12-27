package com.xavierverse.fixer.config;

import com.google.gson.JsonParser;
import com.xavierverse.fixer.core.FeatureRegistry;
import com.xavierverse.fixer.core.TestFeature;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ConfigManagerTest {
    private static final FeatureRegistry REGISTRY = new FeatureRegistry(
            new TestFeature("alpha", "XVF-901", true, true, true),
            new TestFeature("beta", "XVF-902", false, true, true));
    private static final String VALID = """
            {"configVersion":1,"features":{"alpha":{"enabled":false},"beta":{"enabled":true}}}
            """;

    @TempDir Path directory;

    private Path path() {
        return directory.resolve(ConfigManager.FILE_NAME);
    }

    private ConfigManager start() {
        return new ConfigManager(directory, REGISTRY);
    }

    private void noTemporaryFiles() throws IOException {
        try (var files = Files.list(directory)) {
            assertEquals(java.util.List.of(path()), files.toList());
        }
    }

    @Test
    void firstRunCreatesOnlyRegisteredFeatures() throws IOException {
        var empty = new ConfigManager(directory.resolve("empty"), new FeatureRegistry());
        assertTrue(empty.features().snapshot().isEmpty());
        var root = JsonParser.parseString(Files.readString(directory.resolve("empty").resolve(ConfigManager.FILE_NAME)));
        assertEquals(JsonParser.parseString("{\"configVersion\":1,\"features\":{}}"), root);
        var config = start();
        assertEquals(Map.of("alpha", true, "beta", false), config.features().snapshot());
        assertEquals(JsonParser.parseString("""
                {"configVersion":1,"features":{"alpha":{"enabled":true},"beta":{"enabled":false}}}
                """), JsonParser.parseString(Files.readString(path())));
    }

    @Test
    void validConfigIsNotReformattedAndNoOpDoesNotWrite() throws IOException {
        Files.writeString(path(), VALID);
        var config = new ConfigManager(new AtomicConfigFile(path(), (temp, target) -> fail("unexpected write")), REGISTRY);
        config.reload();
        assertFalse(config.setEnabled("beta", true));
        assertEquals(VALID, Files.readString(path()));
        noTemporaryFiles();
    }

    @Test
    void defaultsAndTogglesPreserveUnknownDataAndExplicitFalseAcrossRestart() throws IOException {
        Files.writeString(path(), """
                {"configVersion":1,"unknown":[null,{"text":"香港 <test>","number":12345678901234567890}],
                 "features":{"alpha":{"enabled":false,"extra":null},"beta":{"level":4},
                             "future":{"enabled":true,"extra":[1,2]}}}
                """);
        var config = start();
        assertEquals(Map.of("alpha", false, "beta", false), config.features().snapshot());
        assertTrue(config.setEnabled("beta", true));
        assertTrue(config.features().isEnabled("beta"));
        assertEquals(config.features().snapshot(), start().features().snapshot());
        assertEquals(JsonParser.parseString("""
                {"configVersion":1,"unknown":[null,{"text":"香港 <test>","number":12345678901234567890}],
                 "features":{"alpha":{"enabled":false,"extra":null},"beta":{"level":4,"enabled":true},
                             "future":{"enabled":true,"extra":[1,2]}}}
                """), JsonParser.parseString(Files.readString(path())));
        assertTrue(Files.readString(path()).contains("12345678901234567890"));
        noTemporaryFiles();
    }

    @Test
    void newFeatureIsSupplementedWithoutResettingExistingSettings() throws IOException {
        var one = new FeatureRegistry(new TestFeature("alpha", "XVF-901", true, true, true));
        assertTrue(new ConfigManager(directory, one).setEnabled("alpha", false));
        var config = start();
        assertEquals(Map.of("alpha", false, "beta", false), config.features().snapshot());
        assertTrue(JsonParser.parseString(Files.readString(path())).getAsJsonObject()
                .getAsJsonObject("features").getAsJsonObject("beta").has("enabled"));
    }

    @Test
    void validReloadChangesTheSameLiveViewAndPersistsSupplementedDefaults() throws IOException {
        var config = start();
        var live = config.features();
        Files.writeString(path(), VALID);
        config.reload();
        assertEquals(Map.of("alpha", false, "beta", true), live.snapshot());
        Files.writeString(path(), "{\"configVersion\":1,\"features\":{\"alpha\":{\"enabled\":false}}}");
        config.reload();
        assertEquals(Map.of("alpha", false, "beta", false), live.snapshot());
        assertTrue(Files.readString(path()).contains("\"beta\""));
        assertTrue(config.setEnabled("alpha", true));
        assertEquals(live.snapshot(), start().features().snapshot());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", "null", "[]", "{", "{}", "{\"configVersion\":1}",
            "{\"configVersion\":2,\"features\":{}}", "{\"configVersion\":1.0,\"features\":{}}",
            "{\"configVersion\":\"1\",\"features\":{}}", "{\"configVersion\":1,\"features\":null}",
            "{\"configVersion\":1,\"features\":[]}", "{\"configVersion\":1,\"features\":{\"alpha\":false}}",
            "{\"configVersion\":1,\"features\":{\"alpha\":{\"enabled\":null}}}",
            "{\"configVersion\":1,\"features\":{\"alpha\":{\"enabled\":\"false\"}}}",
            "{\"configVersion\":1,\"features\":{\"alpha\":{\"enabled\":false},\"beta\":{\"enabled\":0}}}",
            "{\"configVersion\":1,\"features\":{\"beta\":{\"enabled\":true,\"enabled\":false}}}",
            "{\"configVersion\":1,\"features\":{},\"features\":{}}",
            "{\"configVersion\":1,\"features\":{}} {}",
            "{\"configVersion\":1,/*comment*/\"features\":{}}",
            "{\"configVersion\":1,\"features\":{\"alpha\":{\"enabled\":FALSE}}}",
            "{\"configVersion\":1,\"features\":{},\"extra\":truE}",
            "{\"configVersion\":1,\"features\":{},\"extra\":\"bad\\'escape\"}",
            "{\"configVersion\":1,\"features\":{},\"extra\":\"line\nbreak\"}"
    })
    void invalidReloadKeepsSnapshotAndFile(String invalid) throws IOException {
        var config = start();
        var previous = config.features().snapshot();
        Files.writeString(path(), invalid);
        assertThrows(IOException.class, config::reload);
        assertSame(previous, config.features().snapshot());
        assertEquals(invalid, Files.readString(path()));
        noTemporaryFiles();
    }

    @Test
    void escapedStringsAndUppercaseExponentRemainValid() throws IOException {
        String input = """
                {"configVersion":1,"features":{},"tag":"A\\\"B\\\\C\\nFALSE","value":1.2E+5}
                """;
        Files.writeString(path(), input);
        var config = start();
        assertTrue(config.setEnabled("alpha", false));
        var result = JsonParser.parseString(Files.readString(path())).getAsJsonObject();
        assertEquals("A\"B\\C\nFALSE", result.get("tag").getAsString());
        assertEquals(120000, result.get("value").getAsInt());
    }

    @Test
    void realFilesystemFailureDoesNotPublishNewState() throws IOException {
        var config = start();
        var previous = config.features().snapshot();
        Path backup = directory.resolve("saved.json");
        Files.move(path(), backup);
        Files.createDirectory(path());
        assertThrows(IOException.class, () -> config.setEnabled("alpha", false));
        assertSame(previous, config.features().snapshot());
        assertTrue(Files.isDirectory(path()));
        Files.delete(path());
        Files.move(backup, path());
        noTemporaryFiles();
        assertTrue(config.setEnabled("alpha", false));
        assertFalse(start().features().isEnabled("alpha"));
    }

    @Test
    void invalidUtf8CannotOverwriteLastGoodState() throws IOException {
        var config = start();
        var previous = config.features().snapshot();
        byte[] bytes = {(byte) 0xc3, (byte) 0x28};
        Files.write(path(), bytes);
        assertThrows(IOException.class, config::reload);
        assertSame(previous, config.features().snapshot());
        assertArrayEquals(bytes, Files.readAllBytes(path()));
    }

    @Test
    void damagedStartupIsProtectedUntilRepairedAndReloaded() throws IOException {
        Files.writeString(path(), "{broken");
        var config = start();
        assertEquals(Map.of("alpha", true, "beta", false), config.features().snapshot());
        assertThrows(IOException.class, () -> config.setEnabled("alpha", false));
        assertEquals("{broken", Files.readString(path()));
        Files.writeString(path(), VALID);
        config.reload();
        assertFalse(config.features().isEnabled("alpha"));
        assertTrue(config.setEnabled("alpha", true));
        assertTrue(start().features().isEnabled("alpha"));
    }

    @Test
    void refusesToOverwriteExternalEditsOrRegenerateMissingFileDuringReload() throws IOException {
        var config = start();
        var previous = config.features().snapshot();
        Files.writeString(path(), VALID);
        assertThrows(IOException.class, () -> config.setEnabled("alpha", false));
        assertEquals(VALID, Files.readString(path()));
        assertSame(previous, config.features().snapshot());
        noTemporaryFiles();
        Files.delete(path());
        assertThrows(IOException.class, config::reload);
        assertThrows(IOException.class, () -> config.setEnabled("beta", true));
        assertFalse(Files.exists(path()));
        assertSame(previous, config.features().snapshot());
    }

    @Test
    void unsupportedAtomicMoveRejectsToggleWithoutPublishingOrLeakingTempFile() throws IOException {
        Files.writeString(path(), VALID);
        var calls = new AtomicInteger();
        var config = new ConfigManager(new AtomicConfigFile(path(), (temp, target) -> {
            calls.incrementAndGet();
            assertEquals(target.getParent(), temp.getParent());
            assertTrue(JsonParser.parseString(Files.readString(temp)).getAsJsonObject()
                    .getAsJsonObject("features").getAsJsonObject("alpha").get("enabled").getAsBoolean());
            throw new AtomicMoveNotSupportedException(temp.toString(), target.toString(), "test");
        }), REGISTRY);
        var previous = config.features().snapshot();
        assertThrows(AtomicMoveNotSupportedException.class, () -> config.setEnabled("alpha", true));
        assertEquals(1, calls.get());
        assertSame(previous, config.features().snapshot());
        assertEquals(VALID, Files.readString(path()));
        noTemporaryFiles();
    }

    @Test
    void failedSupplementDuringReloadDoesNotPublishPartialChanges() throws IOException {
        Files.writeString(path(), VALID);
        var config = new ConfigManager(new AtomicConfigFile(path(), (temp, target) -> {
            throw new IOException("simulated failure");
        }), REGISTRY);
        var previous = config.features().snapshot();
        String partial = "{\"configVersion\":1,\"features\":{}}";
        Files.writeString(path(), partial);
        assertThrows(IOException.class, config::reload);
        assertSame(previous, config.features().snapshot());
        assertEquals(partial, Files.readString(path()));
        noTemporaryFiles();
    }

    @Test
    void startupWriteFailureUsesValidValuesAndProtectsOriginal() throws IOException {
        String partial = "{\"configVersion\":1,\"features\":{\"alpha\":{\"enabled\":false}}}";
        Files.writeString(path(), partial);
        var config = new ConfigManager(new AtomicConfigFile(path(), (temp, target) -> {
            throw new IOException("simulated failure");
        }), REGISTRY);
        assertFalse(config.features().isEnabled("alpha"));
        assertThrows(IOException.class, () -> config.setEnabled("beta", true));
        assertEquals(partial, Files.readString(path()));
        noTemporaryFiles();
    }

    @Test
    void capabilitiesAreCheckedBeforeWriting() throws IOException {
        var registry = new FeatureRegistry(
                new TestFeature("alpha", "XVF-901", true, false, true),
                new TestFeature("beta", "XVF-902", false, true, false));
        Files.writeString(path(), VALID);
        var config = new ConfigManager(directory, registry);
        assertThrows(IllegalStateException.class, () -> config.setEnabled("alpha", true));
        assertThrows(IllegalArgumentException.class, () -> config.setEnabled("unknown", true));
        assertEquals(VALID, Files.readString(path()));
        String partial = "{\"configVersion\":1,\"features\":{}}";
        Files.writeString(path(), partial);
        assertThrows(IllegalStateException.class, config::reload);
        assertEquals(partial, Files.readString(path()));
        assertEquals(Map.of("alpha", false, "beta", true), config.features().snapshot());
        assertFalse(config.setEnabled("beta", true));
        Files.writeString(path(), VALID);
        assertTrue(config.setEnabled("beta", false));
        assertFalse(start().features().isEnabled("beta"));
    }
}
