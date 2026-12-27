package com.xavierverse.fixer.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.xavierverse.fixer.config.ConfigManager;
import com.xavierverse.fixer.core.FeatureRegistry;
import com.xavierverse.fixer.core.TestFeature;
import com.xavierverse.fixer.feature.farmland.FarmlandProtection;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class XVFCommandTest {
    private static final FeatureRegistry REGISTRY = new FeatureRegistry(
            new TestFeature("zeta_flag", "XVF-901", true, true, true),
            new TestFeature("alpha", "XVF-902", false, true, true));

    @TempDir Path directory;
    private final CommandDispatcher<ServerCommandSource> dispatcher = new CommandDispatcher<>();
    private ConfigManager config;
    private Source op;
    private Path file;

    // 保留 Minecraft 原本的權限判斷，只替換依賴伺服器的訊息出口。
    private static final class Source extends ServerCommandSource {
        final List<String> replies = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        Source(int level) {
            super(CommandOutput.DUMMY, Vec3d.ZERO, Vec2f.ZERO, null, level, "Test", Text.literal("Test"), null, null);
        }

        @Override
        public void sendFeedback(Supplier<Text> message, boolean broadcast) {
            assertFalse(broadcast);
            replies.add(message.get().getString());
        }

        @Override
        public void sendError(Text message) {
            errors.add(message.getString());
        }
    }

    @BeforeEach
    void register() {
        op = new Source(2);
        file = directory.resolve(ConfigManager.FILE_NAME);
        config = new ConfigManager(directory, REGISTRY);
        XVFCommand.register(dispatcher, config);
    }

    private List<String> suggestions(String input, Source source) {
        return dispatcher.getCompletionSuggestions(dispatcher.parse(input, source)).join()
                .getList().stream().map(Suggestion::getText).toList();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void insufficientPermissionBlocksEveryCommandAndFeatureSuggestions(int level) throws IOException {
        var user = new Source(level);
        String initial = Files.readString(file);
        for (String args : List.of("list", "status", "status alpha", "on alpha", "off zeta_flag", "reload")) {
            assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("xvf " + args, user));
        }
        assertTrue(suggestions("xvf on ", user).isEmpty());
        assertTrue(user.replies.isEmpty());
        assertEquals(initial, Files.readString(file));
        assertFalse(config.features().isEnabled("alpha"));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4})
    void operatorsCanListInRegistrationOrder(int level) throws CommandSyntaxException {
        var user = new Source(level);
        assertEquals(1, dispatcher.execute("xvf list", user));
        assertEquals(List.of("[XVF] Available features (2):", "[XVF] - zeta_flag", "[XVF] - alpha"),
                user.replies);
    }

    @ParameterizedTest
    @ValueSource(strings = {"on", "off", "status"})
    void featureSuggestionsComeFromRegistry(String action) {
        String input = "xvf " + action + " ";
        assertEquals(List.of("alpha", "zeta_flag"), suggestions(input, op));
        assertEquals(List.of("zeta_flag"), suggestions(input + "ze", op));
        assertTrue(suggestions(input + "missing", op).isEmpty());
    }

    @Test
    void summaryAndDetailsUseCurrentStateAndMetadata() throws CommandSyntaxException {
        assertEquals(1, dispatcher.execute("xvf status", op));
        assertEquals(List.of("[XVF] Feature status:", "[XVF] - zeta_flag: ON", "[XVF] - alpha: OFF"), op.replies);
        dispatcher.execute("xvf on alpha", op);
        op.replies.clear();
        assertEquals(1, dispatcher.execute("xvf status alpha", op));
        assertEquals(List.of("[XVF] XVF-902 Test alpha (alpha): ON", "[XVF] Test fixture",
                "[XVF] Category: BLOCK_MECHANICS | Introduced: 1.0.0",
                "[XVF] Default: OFF | Hot toggle: yes | Hot reload: yes"), op.replies);
    }

    @Test
    void togglesPersistAndRepeatedCommandsDoNotClaimAnotherSave() throws Exception {
        for (String action : List.of("on", "off")) {
            String input = "xvf " + action + " alpha";
            boolean enabled = action.equals("on");
            assertEquals(1, dispatcher.execute(input, op));
            assertEquals(enabled, config.features().isEnabled("alpha"));
            assertEquals(enabled, new ConfigManager(directory, REGISTRY).features().isEnabled("alpha"));
            assertTrue(config.features().isEnabled("zeta_flag"));
            assertEquals("[XVF] Configuration saved.", op.replies.getLast());
            op.replies.clear();
            String saved = Files.readString(file);
            assertEquals(1, dispatcher.execute(input, op));
            assertEquals(List.of("[XVF] Test alpha is already " + (enabled ? "ON." : "OFF.")), op.replies);
            assertEquals(saved, Files.readString(file));
            op.replies.clear();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"status", "on", "off"})
    void unknownFeatureDoesNotModifyConfiguration(String action) throws Exception {
        String initial = Files.readString(file);
        assertEquals(0, dispatcher.execute("xvf " + action + " missing", op));
        assertEquals(List.of("[XVF] Error: Unknown feature 'missing'."), op.errors);
        assertTrue(op.replies.isEmpty());
        assertEquals(initial, Files.readString(file));
    }

    @Test
    void missingAndExtraArgumentsCannotToggle() throws Exception {
        assertEquals(0, dispatcher.execute("xvf on", op));
        assertEquals(0, dispatcher.execute("xvf off", op));
        assertEquals(List.of("[XVF] Error: Usage: /xvf on <feature>", "[XVF] Error: Usage: /xvf off <feature>"),
                op.errors);
        assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("xvf on alpha extra", op));
        assertFalse(config.features().isEnabled("alpha"));
    }

    @Test
    void validThenInvalidReloadKeepsLastGoodState() throws Exception {
        Files.writeString(file, """
                {"configVersion":1,"features":{"alpha":{"enabled":true},"zeta_flag":{"enabled":false}}}
                """);
        assertEquals(1, dispatcher.execute("xvf reload", op));
        assertEquals(List.of("[XVF] Configuration reloaded successfully."), op.replies);
        assertTrue(config.features().isEnabled("alpha"));
        assertFalse(config.features().isEnabled("zeta_flag"));
        var previous = config.features().snapshot();
        op.replies.clear();
        String broken = """
                {"configVersion":1,"features":{"zeta_flag":{"enabled":true},"alpha":{"enabled":"false"}}}
                """;
        Files.writeString(file, broken);
        assertEquals(0, dispatcher.execute("xvf reload", op));
        assertTrue(op.errors.getFirst().startsWith("[XVF] Error: Reload failed."));
        assertTrue(op.replies.isEmpty());
        assertSame(previous, config.features().snapshot());
        assertEquals(broken, Files.readString(file));
    }

    @Test
    void cannotOverwritePendingExternalEditOrReportSuccess() throws Exception {
        String edit = Files.readString(file) + "\n";
        Files.writeString(file, edit);
        assertEquals(0, dispatcher.execute("xvf on alpha", op));
        assertTrue(op.replies.isEmpty());
        assertTrue(op.errors.getFirst().startsWith("[XVF] Error: Configuration not saved."));
        assertFalse(config.features().isEnabled("alpha"));
        assertEquals(edit, Files.readString(file));
        assertEquals(1, dispatcher.execute("xvf reload", op));
        assertEquals(1, dispatcher.execute("xvf on alpha", op));
        assertTrue(config.features().isEnabled("alpha"));
    }

    @Test
    void unsupportedOperationsReportNextSteps() throws Exception {
        var limited = new CommandDispatcher<ServerCommandSource>();
        var restricted = new ConfigManager(directory.resolve("limited"), new FeatureRegistry(
                new TestFeature("fixed", "XVF-903", false, false, false),
                new TestFeature("reload_only", "XVF-904", false, false, true)));
        XVFCommand.register(limited, restricted);
        assertEquals(0, limited.execute("xvf on fixed", op));
        assertTrue(op.errors.getLast().contains("restart the server"));
        assertEquals(0, limited.execute("xvf on reload_only", op));
        assertTrue(op.errors.getLast().contains("/xvf reload"));
        Files.writeString(directory.resolve("limited").resolve(ConfigManager.FILE_NAME), """
                {"configVersion":1,"features":{"fixed":{"enabled":true}}}
                """);
        assertEquals(0, limited.execute("xvf reload", op));
        assertTrue(op.errors.getLast().contains("Restart"));
        assertFalse(restricted.features().isEnabled("fixed"));
        assertTrue(op.replies.isEmpty());
    }

    @Test
    void farmlandIsDiscoverableAndCanBeDisabledAcrossRestarts() throws Exception {
        var registry = new FeatureRegistry(new FarmlandProtection());
        var dir = directory.resolve("farmland");
        var runtime = new ConfigManager(dir, registry);
        var commands = new CommandDispatcher<ServerCommandSource>();
        XVFCommand.register(commands, runtime);
        for (String verb : List.of("status", "on", "off")) {
            var parsed = commands.parse("xvf " + verb + " farm", op);
            assertEquals(List.of("farmland_protection"), commands.getCompletionSuggestions(parsed)
                    .join().getList().stream().map(Suggestion::getText).toList());
        }
        assertEquals(1, commands.execute("xvf status farmland_protection", op));
        assertTrue(op.replies.contains("[XVF] XVF-001 Farmland Protection (farmland_protection): ON"));
        assertEquals(1, commands.execute("xvf off farmland_protection", op));
        assertFalse(runtime.features().isEnabled(FarmlandProtection.ID));
        assertFalse(new ConfigManager(dir, registry).features().isEnabled(FarmlandProtection.ID));
        assertEquals(1, commands.execute("xvf on farmland_protection", op));
        assertTrue(runtime.features().isEnabled(FarmlandProtection.ID));
    }

    @Test
    void emptyRegistryExposesNoTestFeatures() throws CommandSyntaxException {
        var empty = new CommandDispatcher<ServerCommandSource>();
        XVFCommand.register(empty, new ConfigManager(directory.resolve("empty"), new FeatureRegistry()));
        assertEquals(1, empty.execute("xvf list", op));
        assertEquals(1, empty.execute("xvf status", op));
        assertEquals(List.of("[XVF] Available features (0):", "[XVF] No features registered."), op.replies);
        assertTrue(empty.getCompletionSuggestions(empty.parse("xvf on ", op)).join().isEmpty());
    }
}
