package com.xavierverse.fixer;

import com.xavierverse.fixer.command.XVFCommand;
import com.xavierverse.fixer.config.ConfigManager;
import com.xavierverse.fixer.core.FeatureRegistry;
import com.xavierverse.fixer.core.FeatureView;
import com.xavierverse.fixer.core.XVFLog;
import com.xavierverse.fixer.feature.farmland.FarmlandProtection;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class XavierVerseFixer implements DedicatedServerModInitializer {
    public static final String MOD_ID = "xavierverse_fixer";
    private static volatile ConfigManager config;

    public static FeatureView features() {
        return config.features();
    }

    @Override
    public void onInitializeServer() {
        var registry = new FeatureRegistry(new FarmlandProtection());
        config = new ConfigManager(FabricLoader.getInstance().getConfigDir(), registry);
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                XVFCommand.register(dispatcher, config));
        XVFLog.info("XavierVerse-fixer initialized on the dedicated server. Registered features: {}.",
                registry.ids().size());
        ServerLifecycleEvents.SERVER_STARTED.register(server -> XVFLog.info("Server started."));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> XVFLog.info("Server stopped."));
    }
}
