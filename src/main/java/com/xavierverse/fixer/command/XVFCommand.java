package com.xavierverse.fixer.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.xavierverse.fixer.config.ConfigManager;
import com.xavierverse.fixer.core.Feature;
import com.xavierverse.fixer.core.FeatureView;
import java.io.IOException;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class XVFCommand {
    private static final int REQUIRED_LEVEL = 2;
    private static final String PREFIX = "[XVF] ";
    private final ConfigManager config;
    private final FeatureView features;

    private XVFCommand(ConfigManager config) {
        this.config = config;
        features = config.features();
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, ConfigManager config) {
        var command = new XVFCommand(config);
        var root = literal("xvf").requires(source -> source.hasPermissionLevel(REQUIRED_LEVEL))
                .then(literal("list").executes(ctx -> command.list(ctx.getSource())))
                .then(literal("reload").executes(ctx -> command.reload(ctx.getSource())))
                .then(literal("status")
                        .executes(ctx -> command.status(ctx.getSource()))
                        .then(command.featureArgument().executes(ctx ->
                                command.details(ctx.getSource(), getString(ctx, "feature")))));
        for (boolean enabled : new boolean[]{true, false}) {
            String action = enabled ? "on" : "off";
            root.then(literal(action)
                    .executes(ctx -> error(ctx.getSource(), "Usage: /xvf " + action + " <feature>"))
                    .then(command.featureArgument().executes(ctx ->
                            command.toggle(ctx.getSource(), getString(ctx, "feature"), enabled))));
        }
        dispatcher.register(root);
    }

    private RequiredArgumentBuilder<ServerCommandSource, String> featureArgument() {
        return argument("feature", StringArgumentType.word()).suggests((ctx, builder) -> {
            if (!ctx.getSource().hasPermissionLevel(REQUIRED_LEVEL)) {
                return Suggestions.empty();
            }
            return CommandSource.suggestMatching(features.registry().ids(), builder);
        });
    }

    private int list(ServerCommandSource source) {
        var ids = features.registry().ids();
        reply(source, "Available features (" + ids.size() + "):");
        ids.forEach(id -> reply(source, "- " + id));
        return 1;
    }

    private int status(ServerCommandSource source) {
        var states = features.snapshot();
        if (states.isEmpty()) {
            return reply(source, "No features registered.");
        }
        reply(source, "Feature status:");
        for (String id : features.registry().ids()) {
            reply(source, "- " + id + ": " + state(states.get(id)));
        }
        return 1;
    }

    private int details(ServerCommandSource source, String id) {
        Feature feature = features.registry().find(id).orElse(null);
        if (feature == null) {
            return unknown(source, id);
        }
        reply(source, feature.code() + " " + feature.name() + " (" + id + "): " + state(features.isEnabled(id)));
        reply(source, feature.description());
        reply(source, "Category: " + feature.category() + " | Introduced: " + feature.introducedVersion());
        return reply(source, "Default: " + state(feature.defaultEnabled())
                + " | Hot toggle: " + (feature.supportsHotToggle() ? "yes" : "no")
                + " | Hot reload: " + (feature.supportsHotReload() ? "yes" : "no"));
    }

    private int toggle(ServerCommandSource source, String id, boolean enabled) {
        Feature feature = features.registry().find(id).orElse(null);
        if (feature == null) {
            return unknown(source, id);
        }
        try {
            if (!config.setEnabled(id, enabled)) {
                return reply(source, feature.name() + " is already " + state(enabled) + ".");
            }
        } catch (IllegalStateException unsupported) {
            return error(source, id + " does not support hot toggling. Edit the configuration and "
                    + (feature.supportsHotReload() ? "run /xvf reload." : "restart the server."));
        } catch (IOException failure) {
            return error(source, "Configuration not saved. State unchanged. Check the server log and reload.");
        }
        reply(source, feature.name() + (enabled ? " enabled." : " disabled."));
        return reply(source, "Configuration saved.");
    }

    private int reload(ServerCommandSource source) {
        try {
            config.reload();
        } catch (IllegalStateException unsupported) {
            return error(source, unsupported.getMessage() + ". State unchanged. Restart to apply this change.");
        } catch (IOException failure) {
            return error(source, "Reload failed. State unchanged. Check the configuration and server log.");
        }
        return reply(source, "Configuration reloaded successfully.");
    }

    private static String state(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    private static int unknown(ServerCommandSource source, String id) {
        return error(source, "Unknown feature '" + id + "'.");
    }

    private static int error(ServerCommandSource source, String message) {
        source.sendError(Text.literal(PREFIX + "Error: " + message));
        return 0;
    }

    private static int reply(ServerCommandSource source, String message) {
        source.sendFeedback(() -> Text.literal(PREFIX + message), false);
        return 1;
    }
}
