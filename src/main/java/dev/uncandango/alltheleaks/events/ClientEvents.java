package dev.uncandango.alltheleaks.events;

import dev.uncandango.alltheleaks.utils.Messages;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.commands.ATLCommands;
import dev.uncandango.alltheleaks.config.ATLProperties;
import dev.uncandango.alltheleaks.feature.common.mods.minecraft.MemoryMonitor;
import dev.uncandango.alltheleaks.mixin.Trackable;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.report.ReportManager;
import dev.uncandango.alltheleaks.screen.LeakScreen;
import dev.uncandango.alltheleaks.screen.Toasts;
import dev.uncandango.alltheleaks.utils.MemoryStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
//? if <=1.21.1 {
/*import dev.uncandango.alltheleaks.exceptions.ATLUnsupportedOperation;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
*///?} else {
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;
import org.jspecify.annotations.Nullable;
//?}
//? if forge {
/*import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.LoadingModList;
*///?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
//?}
//? if 1.21.1 {
/*import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
*///?}

//? if <=1.20.1 {
/*@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = AllTheLeaks.MOD_ID)
*///?} else {
@EventBusSubscriber(value = Dist.CLIENT, modid = AllTheLeaks.MOD_ID)
//?}
public class ClientEvents {

    //? if <=1.21.1 {
    /*private static final boolean IS_BETTERF3_LOADED = LoadingModList.get().getModFileById("betterf3") != null;
    *///?} else {
    private static final boolean IS_BETTERF3_LOADED = FMLLoader.getCurrent().getLoadingModList()
            .getModFileById("betterf3") != null;
    private static final DebugEntryCategory ALLTHELEAKS_DEBUG_CATEGORY = new DebugEntryCategory(
            Component.translatable("debug.options.category.alltheleaks"),
            3.0F);
    //?}

    @SubscribeEvent
    //? if <=1.20.1 {
    /*public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
    *///?} else {
    public static void onClientTick(ClientTickEvent.Post event) {
    //?}
        ReportManager.tick();
        Toasts.tick();
    }

    @SubscribeEvent
    public static void onTitleScreen(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof TitleScreen screen && ATLProperties.get().mainMenuButton) {
            event.addListener(Button
                    .builder(Component.literal("ATL"), button -> Minecraft.getInstance().setScreen(new LeakScreen(screen)))
                    .bounds(4, 4, 30, 20).tooltip(Tooltip.create(Messages.of("screen.title"))).build());
        }
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        ATLCommands.registerClientCommands(event.getDispatcher(), event.getBuildContext());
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
        //? if <=1.21.1 {
        /*// Newer clients do not have all recipes
        if (event.getPlayer() != null)
            Trackable.startTracking(event.getPlayer().connection.getRecipeManager());
        *///?}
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

    static boolean isDebugScreenOpen() {
        //? if <=1.20.1 {
        /*return Minecraft.getInstance().options.renderDebug;
        *///?} else {
        return Minecraft.getInstance().getDebugOverlay().showDebugScreen();
        //?}
    }

    private static boolean shouldShowLeakSummary() {
        return ATLProperties.get().showSummaryOnDebugScreen && !IS_BETTERF3_LOADED
                && isDebugScreenOpen() && Minecraft.getInstance().player != null;
    }

    //? if <=1.21.1 {
    /*@SubscribeEvent
    public static void addDebugOSMemoryUsed(CustomizeGuiOverlayEvent.DebugText event) {
        // Forge also posts this event while the debug screen is closed
        if (MemoryStats.ENABLED && !IS_BETTERF3_LOADED && isDebugScreenOpen()) {
            var right = event.getRight();
            right.add(Math.min(4, right.size()), MemoryStats.getMemoryWorkingSetSize());
        }
    }

    @SubscribeEvent
    public static void onDebugRender(CustomizeGuiOverlayEvent.DebugText event) {
        if (shouldShowLeakSummary()) {
            event.getLeft().addAll(MemoryMonitor.getFullSummary(MemoryMonitor.DEBUG_MOD_PREFIX, true));
        }
    }

    @SubscribeEvent
    public static void onWorldSelection(ScreenEvent.Opening event) {
        var screen = event.getNewScreen();
        if (screen instanceof DatapackLoadFailureScreen
                || screen instanceof DisconnectedScreen
                || screen instanceof SelectWorldScreen) {

            int errors = ATLUnsupportedOperation.getErrorCount();
            if (errors > 0) {
                var toastcomponent = Minecraft.getInstance().getToasts();
                SystemToast.addOrUpdate(toastcomponent,
                        //? if <=1.20.1 {
                        /^SystemToast.SystemToastIds.WORLD_ACCESS_FAILURE,
                        ^///?} else {
                        SystemToast.SystemToastId.WORLD_ACCESS_FAILURE,
                        //?}
                        Messages.of("dedupe.title"),
                        Messages.of("dedupe.toast", errors));
            }
        }
    }
    *///?} else {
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
                if (shouldShowLeakSummary()) {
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
    //?}
}
