package dev.uncandango.alltheleaks.leaks.common.mods.xaerolib;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

// Bundled in the Xaero mods
@Issue(modId = "xaerolib", versionRange = "*", description = "Clears `ServerConfigManager#server` of every config channel on server stopped", suspects = {
        "xaero.lib.common.config.server.ServerConfigManager#server", "xaero.common.HudMod#hudConfigs",
        "xaero.lib.XaeroLib#libConfigChannel", "xaero.map.WorldMap#configChannel",
        "xaero.lib.client.config.sync.ClientConfigSynchronizer#currentInputChannel",
        "xaero.lib.common.config.channel.register.ConfigChannelRegistry#channels",
        "xaero.lib.common.permission.system.ForgePermissionSystem#NODE_MAP",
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
    public static final VarHandle REGISTRY;
    public static final MethodHandle GET_CONFIG_MANAGER;
    public static final VarHandle SERVER;

    static {
        var registry = ReflectionHelper.getClass("xaero.lib.common.config.channel.register.ConfigChannelRegistry");
        var channel = ReflectionHelper.getClass("xaero.lib.common.config.channel.ConfigChannel");
        var configManager = ReflectionHelper.getClass("xaero.lib.common.config.server.ServerConfigManager");
        REGISTRY = ReflectionHelper.getFieldFromClass(registry, "INSTANCE", registry, true);
        GET_CONFIG_MANAGER = ReflectionHelper.getMethodFromClass(channel, "getServerConfigManager",
                MethodType.methodType(configManager), false);
        SERVER = ReflectionHelper.getFieldFromClass(configManager, "server", MinecraftServer.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearServer);
    }

    private void clearServer(ServerStoppedEvent event) {
        try {
            for (Object channel : (Iterable<?>) REGISTRY.get()) {
                Object configManager = GET_CONFIG_MANAGER.invoke(channel);
                if (SERVER.get(configManager) == event.getServer()) {
                    SERVER.set(configManager, (MinecraftServer) null);
                }
            }
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Error while trying to clear server from XaeroLib", e);
        }
    }
}
