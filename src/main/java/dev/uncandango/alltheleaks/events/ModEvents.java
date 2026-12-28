package dev.uncandango.alltheleaks.events;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.config.ATLProperties;
import dev.uncandango.alltheleaks.feature.common.mods.minecraft.MemoryMonitor;
import dev.uncandango.alltheleaks.feature.common.mods.minecraft.SaveWithLoadedChunks;
import dev.uncandango.alltheleaks.leaks.IssueManager;
import dev.uncandango.alltheleaks.mixin.Trackable;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.report.ReportManager;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
//? if <=1.21.1 {
/*import dev.uncandango.alltheleaks.exceptions.ATLUnsupportedOperation;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
*///?} else {
import net.minecraft.util.Util;
//?}
//? if forge {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.CrashReportCallables;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;
*///?} else {
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.CrashReportCallables;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
//?}
//? if 1.21.1 {
/*import net.neoforged.neoforge.server.ServerLifecycleHooks;
*///?}
import org.spongepowered.asm.logging.ILogger;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.throwables.ClassAlreadyLoadedException;
import org.spongepowered.asm.mixin.transformer.Config;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.perf.Profiler;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.util.HashSet;
import java.util.Set;

// Events of the mod bus, the ones of the game bus are in CommonEvents
//? if <=1.20.1 {
/*@Mod.EventBusSubscriber(modid = AllTheLeaks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
*///?} else {
@EventBusSubscriber(modid = AllTheLeaks.MOD_ID)
//?}
public class ModEvents {

    //? if forge {
    /*@SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(SaveWithLoadedChunks::registerChunkLoader);
        event.enqueueWork(IssueManager::initiateIssues);
    }
    *///?} else {
    @SubscribeEvent
    public static void commonSetup(InterModProcessEvent event) {
        event.enqueueWork(IssueManager::initiateIssues);
    }

    @SubscribeEvent
    public static void registerChunkLoader(RegisterTicketControllersEvent event) {
        event.register(SaveWithLoadedChunks.ATL_CHUNKLOADER);
    }
    //?}

    @SubscribeEvent
    public static void onModLoadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            //? if <=1.21.1 {
            /*if (ATLProperties.get().ingredientDedupe) {
                ReportManager.registerTask("ingame_ingredient_dedupe_errors", 300,
                        ModEvents::reportIngameIngredientDedupeErrors);
            }
            *///?}
            ReportManager.registerTask("clear_memory_leak_map", 6000, Trackable::clearNullReferences);
            CrashReportCallables.registerCrashCallable("AllTheLeaks", ModEvents::generateReportForCrashReport);
            var logIntervalInTicks = ATLProperties.get().logIntervalInMinutes * 60 * 20;
            ReportManager.registerTask("passive_memory_leak_report", logIntervalInTicks,
                    () -> MemoryMonitor.logFullSummary(AllTheLeaks.LOGGER::info));
            if (isClient()) {
                ReportManager.registerTask("clear_updateable_level_refs", 6000, UpdateableLevel::clearNullReferences);
                ReportManager.registerTask("update_leak_summary", 100, MemoryMonitor::updateLeakSummary,
                        ClientEvents::isDebugScreenOpen);
            }

            if (ATLProperties.get().memoryUsageWarningPercentage > 0) {
                ReportManager.registerTask("too_much_memory_usage", 100, MemoryMonitor::tooMuchMemoryUsage);
            }

            if (AllTheLeaks.INDEV) {
                AllTheLeaks.LOGGER.info("Dev args is ON");
                auditMyMixinsOnly();
            }
        });
    }

    private static boolean isClient() {
        //? if <=1.21.1 {
        /*return FMLEnvironment.dist.isClient();
        *///?} else {
        return FMLEnvironment.getDist().isClient();
        //?}
    }

    private static void auditMyMixinsOnly() {
        try {
            Class<?> MIXIN_CONFIG_CLASS = ReflectionHelper
                    .getClass("org.spongepowered.asm.mixin.transformer.MixinConfig");
            MethodHandle unhandledMixinsMH = ReflectionHelper.getMethodFromClass(MIXIN_CONFIG_CLASS,
                    "getUnhandledTargets", MethodType.methodType(Set.class), false);
            var config = Config.create("alltheleaks.mixins.json", MixinEnvironment.getCurrentEnvironment());
            Set<String> unhandled = (Set<String>) unhandledMixinsMH.invoke(config.getConfig());
            var unhandledCopy = new HashSet<>(unhandled);
            ILogger auditLogger = MixinService.getService().getLogger("mixin.audit");

            for (String target : unhandledCopy) {
                try {
                    auditLogger.info("Force-loading class {}", target);
                    MixinService.getService().getClassProvider().findClass(target, true);
                } catch (ClassNotFoundException ex) {
                    auditLogger.error("Could not force-load " + target, ex);
                }
            }

            for (String target : (Set<String>) unhandledMixinsMH.invoke(config.getConfig())) {
                ClassAlreadyLoadedException ex = new ClassAlreadyLoadedException(target + " was already classloaded");
                auditLogger.error("Could not force-load " + target, ex);
            }

            if (MixinEnvironment.getCurrentEnvironment().getOption(MixinEnvironment.Option.DEBUG_PROFILER)) {
                Profiler.printAuditSummary();
            }

        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Error while auditing mixins", e);
        }
    }

    //? if <=1.21.1 {
    /*private static final ClickEvent LINK_TO_REPORT = new ClickEvent(ClickEvent.Action.OPEN_URL,
            "https://github.com/pietro-lopes/AllTheLeaks/issues/5");
    private static final HoverEvent HOVER_LINK = new HoverEvent(HoverEvent.Action.SHOW_TEXT,
            Component.literal("Click here").withStyle(ChatFormatting.GREEN));
    private static final Component REPORT_TO_DEV = Component.literal("[report to developer]").withStyle(
            style -> style.withClickEvent(LINK_TO_REPORT).withHoverEvent(HOVER_LINK).withColor(ChatFormatting.GREEN));

    private static void reportIngameIngredientDedupeErrors() {
        if (isClient()) {
            var player = Minecraft.getInstance().player;
            if (player != null) {
                var count = ATLUnsupportedOperation.getUnreportedErrorCount();
                if (count > 0) {
                    var message = Component.translatable(
                            "[AllTheLeaks] There are %s errors related to Ingredient Dedupe, check logs for more info and %s.",
                            count, REPORT_TO_DEV).withStyle(ChatFormatting.RED);
                    player.sendSystemMessage(message);
                }
            }
        } else {
            var server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                var count = ATLUnsupportedOperation.getUnreportedErrorCount();
                if (count > 0) {
                    AllTheLeaks.LOGGER.warn(
                            "[AllTheLeaks] There are {} errors related to Ingredient Dedupe, check logs for more info and report to {}.",
                            count, "https://github.com/pietro-lopes/AllTheLeaks/issues/5");
                }
            }
        }
    }
    *///?}

    private static String generateReportForCrashReport() {
        ReportManager.crashReports++;
        if (ReportManager.crashReports % 2 == 1) {
            MemoryMonitor.runExplicitGc();
        }
        Trackable.clearNullReferences();
        // if (ReportManager.crashReports % 2 == 0) MemoryMonitor.dumpHeap();
        var sb = new StringBuilder();
        sb.append("\n");
        //? if <=1.21.1 {
        /*if (ATLProperties.get().ingredientDedupe) {
            sb.append("\t\tIngredient Dedupe Errors: ").append(ATLUnsupportedOperation.getErrorCount()).append("\n");
        }
        *///?}

        sb.append("\t\tEvents:\n");
        MemoryMonitor.getEventsSummary().forEach(line -> {
            sb.append("\t\t  ").append(line).append("\n");
        });

        sb.append("\t\tExplicit GC Last Run: ").append(MemoryMonitor.isExplicitGcDisabled() ? "Disabled"
                : (Util.getMillis() - MemoryMonitor.lastRunGc()) + "ms ago").append("\n");

        if (MemoryMonitor.isExplicitGcDisabled()) {
            sb.append("\t\tNote: Values below are not accurate due to -XX:+DisableExplicitGC arguments you are using")
                    .append("\n");
        }
        sb.append("\t\tLeaking objects:\n");
        Trackable.getSummary().forEach((baseClazz, mapCount) -> {
            if (!mapCount.isEmpty())
                sb.append("\t\t  ").append(baseClazz.getSimpleName()).append(":\n");
            mapCount.forEach((innerClazz, count) -> {
                sb.append("\t\t    ").append(innerClazz.getSimpleName()).append(": ").append(count).append("\n");
            });
        });
        return sb.toString();
    }
}
