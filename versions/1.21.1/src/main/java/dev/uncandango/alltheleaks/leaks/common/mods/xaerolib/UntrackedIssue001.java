package dev.uncandango.alltheleaks.leaks.common.mods.xaerolib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import xaero.lib.common.config.channel.ConfigChannel;
import xaero.lib.common.config.channel.register.ConfigChannelRegistry;
import xaero.lib.common.config.server.ServerConfigManager;
import java.lang.invoke.MethodType;
import java.util.Iterator;

@Issue(modId = "xaerolib", versionRange = "[1.0.45,)", description = "Clears `ServerConfigManager#server` of all config channels when the server stops", suspects = {
        "xaero.lib.common.config.server.ServerConfigManager#server", "xaero.common.HudMod#hudConfigs",
        "xaero.lib.XaeroLib#libConfigChannel", "xaero.map.WorldMap#configChannel",
        "xaero.lib.client.config.sync.ClientConfigSynchronizer#currentInputChannel",
        "xaero.lib.common.config.channel.register.ConfigChannelRegistry#channels",
        "xaero.lib.common.permission.system.NeoForgePermissionSystem#NODE_MAP",
        "xaero.hud.minimap.info.InfoDisplays$$Lambda#arg$1", "xaero.hud.minimap.info.BuiltInInfoDisplays#COORDINATES",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#OVERWORLD_COORDINATES",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#CHUNK_COORDINATES",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#ANGLES", "xaero.hud.minimap.info.BuiltInInfoDisplays#DIMENSION",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#BIOME", "xaero.hud.minimap.info.BuiltInInfoDisplays#WEATHER",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#LIGHT_LEVEL", "xaero.hud.minimap.info.BuiltInInfoDisplays#TIME",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#REAL_TIME", "xaero.hud.minimap.info.BuiltInInfoDisplays#HIGHLIGHTS",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#LIGHT_OVERLAY_INDICATOR",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#MANUAL_CAVE_MODE_INDICATOR",
        "xaero.hud.minimap.info.BuiltInInfoDisplays#CUSTOM_SUB_WORLD",
        "xaero.hud.minimap.radar.category.EntityRadarCategoryManager#rootCategoryConfig",
        "xaero.lib.common.permission.PermissionRegistry#mods" }, through = "xaero.lib.common.config.server.ServerConfigManager")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ConfigChannelRegistry.class, "INSTANCE", ConfigChannelRegistry.class, true);
        ReflectionHelper.getMethodFromClass(ConfigChannelRegistry.class, "iterator",
                MethodType.methodType(Iterator.class), false);
        ReflectionHelper.getMethodFromClass(ConfigChannel.class, "getServerConfigManager",
                MethodType.methodType(ServerConfigManager.class), false);
        ReflectionHelper.getMethodFromClass(ServerConfigManager.class, "getServer",
                MethodType.methodType(MinecraftServer.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::forgetServer);
    }

    // The getter forgets a server that has stopped, but it is not called without a new server
    private void forgetServer(ServerStoppedEvent event) {
        for (var channel : ConfigChannelRegistry.INSTANCE)
            channel.getServerConfigManager().getServer();
    }
}
