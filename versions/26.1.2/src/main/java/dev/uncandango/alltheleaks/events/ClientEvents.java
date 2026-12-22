package dev.uncandango.alltheleaks.events;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.commands.ATLCommands;
import dev.uncandango.alltheleaks.config.ATLProperties;
import dev.uncandango.alltheleaks.feature.common.mods.minecraft.MemoryMonitor;
import dev.uncandango.alltheleaks.mixin.Trackable;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.report.ReportManager;
import dev.uncandango.alltheleaks.utils.MemoryStats;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = AllTheLeaks.MOD_ID)
public class ClientEvents {

    private static final DebugEntryCategory ALLTHELEAKS_DEBUG_CATEGORY = new DebugEntryCategory(
            Component.translatable("debug.options.category.alltheleaks"),
            3.0F);

    @SubscribeEvent
    public static void registerDebugEntries(RegisterDebugEntriesEvent event) {
        var osMemoryId = Identifier.fromNamespaceAndPath(AllTheLeaks.MOD_ID, "os_memory");
        event.register(osMemoryId, new DebugScreenEntry() {
            @Override
            public void display(DebugScreenDisplayer displayer, @Nullable Level serverOrClientLevel,
                    @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
                if (MemoryStats.ENABLED && !IS_BETTERF3_LOADED) {
                    displayer.addToGroup(osMemoryId, MemoryStats.getMemoryWorkingSetSize());
                }
            }

            @Override
            public DebugEntryCategory category() {
                return ALLTHELEAKS_DEBUG_CATEGORY;
            }
        });
        event.includeInProfile(osMemoryId, DebugScreenProfile.DEFAULT, DebugScreenEntryStatus.ALWAYS_ON);
        event.includeInProfile(osMemoryId, DebugScreenProfile.PERFORMANCE, DebugScreenEntryStatus.ALWAYS_ON);

        var leakSummaryId = Identifier.fromNamespaceAndPath(AllTheLeaks.MOD_ID, "memory_leaks");
        event.register(leakSummaryId, new DebugScreenEntry() {
            @Override
            public void display(DebugScreenDisplayer displayer, @Nullable Level serverOrClientLevel,
                    @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
                if (!ATLProperties.get().showSummaryOnDebugScreen)
                    return;
                if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()
                        && Minecraft.getInstance().player != null) {
                    if (IS_BETTERF3_LOADED)
                        return;
                    displayer.addToGroup(leakSummaryId,
                            MemoryMonitor.getFullSummary(MemoryMonitor.DEBUG_MOD_PREFIX, true));
                }
            }

            @Override
            public DebugEntryCategory category() {
                return ALLTHELEAKS_DEBUG_CATEGORY;
            }
        });
        event.includeInProfile(leakSummaryId, DebugScreenProfile.DEFAULT, DebugScreenEntryStatus.ALWAYS_ON);
        event.includeInProfile(leakSummaryId, DebugScreenProfile.PERFORMANCE, DebugScreenEntryStatus.ALWAYS_ON);
    }

    @SubscribeEvent
    public static void clientCommands(RegisterClientCommandsEvent event) {
        ATLCommands.registerClientCommands(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ReportManager.tick();
    }

    @SubscribeEvent
    public static void onEntityLeaveLevelEvent(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof RemotePlayer player) {
            Trackable.startTracking(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (event.getConnection().isMemoryConnection()) {
            MemoryMonitor.EventStatistics.WORLD_JOIN_SINGLEPLAYER.increment();
        } else {
            MemoryMonitor.EventStatistics.WORLD_JOIN_MULTIPLAYER.increment();
        }
    }

    @SubscribeEvent
    public static void onClientPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        Trackable.startTracking(event.getOldPlayer());
        MemoryMonitor.EventStatistics.CLIENT_PLAYER_CLONE.increment();
    }

    @SubscribeEvent
    public static void onClientPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        Trackable.startTracking(event.getPlayer());
        MemoryMonitor.EventStatistics.CLIENT_PLAYER_LOGOUT.increment();
    }

    @SubscribeEvent
    public static void onRenderLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        MemoryMonitor.EventStatistics.CLIENT_LEVEL_UPDATE.increment();
        Trackable.clearNullReferences();
        if (event.getLevel() != null && !ReportManager.isRegistered("min_memory_tracker")) {
            ReportManager.registerTask("min_memory_tracker", 1, MemoryMonitor.Statistics::evaluateMemory);
        }
    }

    private static final boolean IS_BETTERF3_LOADED = FMLLoader.getCurrent().getLoadingModList()
            .getModFileById("betterf3") != null;

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        ATLCommands.registerClientCommands(event.getDispatcher(), event.getBuildContext());
    }
}
