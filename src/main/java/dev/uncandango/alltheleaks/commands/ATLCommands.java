package dev.uncandango.alltheleaks.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import dev.uncandango.alltheleaks.utils.LeakCheck;
import dev.uncandango.alltheleaks.utils.Messages;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.config.ATLProperties;
import dev.uncandango.alltheleaks.diag.common.mods.minecraft.DebugNativeImage;
import dev.uncandango.alltheleaks.feature.common.mods.minecraft.MemoryMonitor;
import dev.uncandango.alltheleaks.feature.common.mods.minecraft.SaveWithLoadedChunks;
import dev.uncandango.alltheleaks.heap.FindLeaks;
import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.level.block.Block;
//? if <=1.21.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?} else {
import net.minecraft.resources.Identifier;
//?}
//? if forge {
/*import dev.uncandango.alltheleaks.diag.common.mods.minecraft.DumpIngredientDuplicates;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.server.ServerLifecycleHooks;
*///?} else {
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.uncandango.alltheleaks.diag.common.mods.minecraft.DebugChunkLoading;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
//?}
import org.apache.commons.lang3.mutable.MutableObject;
import org.embeddedt.modernfix.world.ThreadDumper;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class ATLCommands {

    private static boolean isGameMaster(CommandSourceStack source) {
        //? if <=1.21.1 {
        /*return source.hasPermission(2);
        *///?} else {
        // TODO: For review: CommandSourceStack.hasPermission(int) was replaced by
        // PermissionCheck in 26.1.2.
        return Commands.LEVEL_GAMEMASTERS.check(source.permissions());
        //?}
    }

    //? if <=1.21.1 {
    /*private static @Nullable ResourceLocation parseId(String id) {
        return ResourceLocation.tryParse(id);
    }

    private static ResourceLocation getId(ResourceKey<?> key) {
        return key.location();
    }
    *///?} else {
    private static @Nullable Identifier parseId(String id) {
        return Identifier.tryParse(id);
    }

    private static Identifier getId(ResourceKey<?> key) {
        return key.identifier();
    }
    //?}

    public static void registerClientCommands(CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext context) {
        dispatcher.register(
                Commands.literal("atl")
                        .then(
                                Commands.literal("run_explicit_gc")
                                        .executes(cmd -> runGc(cmd.getSource())))
                        .then(Commands.literal("clear_native_images")
                                .executes(cmd -> clearNativeImages(cmd.getSource())))
                        //? if forge {
                        /*.then(Commands.literal("dump_ingredient_duplicates").requires(source -> AllTheLeaks.INDEV)
                                .executes(cmd -> DumpIngredientDuplicates.execute(cmd.getSource())))
                        *///?}
                        .then(
                                Commands.literal("force_refresh")
                                        .executes(cmd -> forceRefresh(cmd.getSource(), true)))
                        .then(
                                findLeaksOptions(Commands.literal("find_leaks"), ATLCommands::findLeaksOnClient, false)
                                        .then(findLeaksOptions(Commands.literal("force"), ATLCommands::findLeaksOnClient, true)))
                        .then(
                                Commands.literal("prune_dumps")
                                        .executes(cmd -> FindLeaks.prune(cmd.getSource(), Minecraft.getInstance())))
                        .then(
                                Commands.literal("process_dump")
                                        .then(FindLeaks.dumpArgument(source -> Minecraft.getInstance())))
                        .then(
                                Commands.literal("dominators")
                                        .then(FindLeaks.dominatorsArgument(source -> Minecraft.getInstance())))
                        .then(
                                Commands.literal("upload_report")
                                        .then(FindLeaks.reportArgument(source -> Minecraft.getInstance())))
                        .then(
                                Commands.literal("reset_statistics")
                                        .executes(cmd -> resetStatistics(cmd.getSource())))
                        .then(
                                Commands.literal("thread_dump").requires(source -> ModList.get().isLoaded("modernfix"))
                                        .executes(cmd -> doModernFixThreadDump(cmd.getSource()))));
    }

    private static int doModernFixThreadDump(CommandSourceStack source) {
        AllTheLeaks.LOGGER.error(ThreadDumper.obtainThreadDump());
        source.sendSystemMessage(Messages.of("thread_dump"));
        return Command.SINGLE_SUCCESS;
    }

    private static int resetStatistics(CommandSourceStack source) {
        runGc(source);
        MemoryMonitor.Statistics.reset();
        return Command.SINGLE_SUCCESS;
    }

    public static void registerCommonCommands(CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext context) {
        dispatcher.register(
                Commands.literal("atl")
                        //? if neoforge {
                        .then(
                                Commands.literal("track_chunk")
                                        .requires(source -> ATLProperties.get().debugChunkLoading)
                                        .executes(cmd -> clearTrackingChunks(cmd.getSource()))
                                        .then(
                                                Commands.argument("x", IntegerArgumentType.integer())
                                                        .then(
                                                                Commands.argument("z", IntegerArgumentType.integer())
                                                                        .executes(cmd -> startTrackingChunks(
                                                                                cmd.getSource(),
                                                                                IntegerArgumentType.getInteger(cmd,
                                                                                        "x"),
                                                                                IntegerArgumentType.getInteger(cmd,
                                                                                        "z"),
                                                                                null))
                                                                        .then(
                                                                                Commands.argument("dimension",
                                                                                        DimensionArgument.dimension())
                                                                                        .executes(
                                                                                                cmd -> startTrackingChunks(
                                                                                                        cmd.getSource(),
                                                                                                        IntegerArgumentType
                                                                                                                .getInteger(
                                                                                                                        cmd,
                                                                                                                        "x"),
                                                                                                        IntegerArgumentType
                                                                                                                .getInteger(
                                                                                                                        cmd,
                                                                                                                        "z"),
                                                                                                        DimensionArgument
                                                                                                                .getDimension(
                                                                                                                        cmd,
                                                                                                                        "dimension")))))))
                        //?}
                        .then(
                                Commands.literal("place_all_block_entities")
                                        .requires(source -> AllTheLeaks.INDEV && source.getServer().isSingleplayer())
                                        .executes(cmd -> placeAllBes(cmd.getSource())))
                        .then(
                                Commands.literal("backup_with_loaded_chunks")
                                        .requires(source -> source.getServer().isSingleplayer()
                                                || isGameMaster(source))
                                        .executes(cmd -> SaveWithLoadedChunks.saveWorld(cmd.getSource())))
                        .then(
                                Commands.literal("load_chunks_from_backup")
                                        .requires(source -> source.getServer().isSingleplayer()
                                                || isGameMaster(source))
                                        .executes(
                                                cmd -> SaveWithLoadedChunks.loadChunksFromSaveFile(cmd.getSource()))));
    }

    public static void registerServerCommands(CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext context) {
        dispatcher.register(
                Commands.literal("atl")
                        .then(
                                Commands.literal("run_explicit_gc")
                                        .executes(cmd -> runGc(cmd.getSource())))
                        .then(
                                Commands.literal("force_refresh")
                                        .executes(cmd -> forceRefresh(cmd.getSource(),
                                                isGameMaster(cmd.getSource()))))
                        .then(
                                findLeaksOptions(Commands.literal("find_leaks"), ATLCommands::findLeaksOnServer, false)
                                        .requires(ATLCommands::isGameMaster)
                                        .then(findLeaksOptions(Commands.literal("force"), ATLCommands::findLeaksOnServer, true)))
                        .then(
                                Commands.literal("prune_dumps")
                                        .requires(ATLCommands::isGameMaster)
                                        .executes(cmd -> FindLeaks.prune(cmd.getSource(), cmd.getSource().getServer())))
                        .then(
                                Commands.literal("process_dump")
                                        .requires(ATLCommands::isGameMaster)
                                        .then(FindLeaks.dumpArgument(CommandSourceStack::getServer)))
                        .then(
                                Commands.literal("dominators")
                                        .requires(ATLCommands::isGameMaster)
                                        .then(FindLeaks.dominatorsArgument(CommandSourceStack::getServer)))
                        .then(
                                Commands.literal("upload_report")
                                        .requires(ATLCommands::isGameMaster)
                                        .then(FindLeaks.reportArgument(CommandSourceStack::getServer)))
                        .then(
                                Commands.literal("reset_statistics")
                                        .executes(cmd -> resetStatistics(cmd.getSource())))
                        .then(
                                Commands.literal("thread_dump").requires(source -> ModList.get().isLoaded("modernfix"))
                                        .executes(cmd -> doModernFixThreadDump(cmd.getSource()))));
    }

    private static int placeAllBes(CommandSourceStack source) {
        Set<String> ignoredBes = new HashSet<>();
        Set<String> ignoredMods = new HashSet<>();

        Path ignoredFile = AllTheLeaks.getLocal().resolve("ignored_block_entities.txt");
        Path ignoredModsFile = AllTheLeaks.getLocal().resolve("ignored_mods.txt");

        if (Files.exists(ignoredFile)) {
            try {
                Files.readAllLines(ignoredFile).stream()
                        .map(ATLCommands::parseId)
                        .filter(Objects::nonNull)
                        .map(Object::toString)
                        .forEach(ignoredBes::add);
            } catch (IOException e) {
                AllTheLeaks.LOGGER.error("Error while trying to read file", e);
            }
        }

        if (Files.exists(ignoredModsFile)) {
            try {
                ignoredMods.addAll(Files.readAllLines(ignoredModsFile));
            } catch (IOException e) {
                AllTheLeaks.LOGGER.error("Error while trying to read file", e);
            }
        }

        //? if forge {
        /*var validBlocks = ReflectionHelper.getFieldFromClass(BlockEntityType.class, "f_58915_", Set.class, false);
        *///?}
        var validBes = source.registryAccess().lookupOrThrow(Registries.BLOCK_ENTITY_TYPE).listElements()
                .map(Holder.Reference::value)
                //? if forge {
                /*.flatMap(bet -> ((Set<Block>) validBlocks.get(bet)).stream())
                *///?} else {
                .flatMap(bet -> bet.getValidBlocks().stream())
                //?}
                .map(Block::builtInRegistryHolder)
                .map(Holder.Reference::unwrapKey)
                .flatMap(Optional::stream)
                .map(ATLCommands::getId)
                .filter(id -> !ignoredBes.contains(id.toString()) && !ignoredMods.contains(id.getNamespace()))
                .toList();

        var player = Objects.requireNonNull(source.getPlayer());
        var dimension = getId(player.level().dimension());
        var server = source.getServer();
        int beIndex = 0;
        int spiralRadius = (int) Math.ceil((Math.sqrt(validBes.size()) - 1) / 2);

        var setBlocksQueue = new ConcurrentLinkedQueue<Pair<BlockPos, String>>();

        for (var pos : BlockPos.spiralAround(player.blockPosition(), spiralRadius, Direction.EAST, Direction.SOUTH)) {
            if (beIndex >= validBes.size()) {
                break;
            }
            var be = validBes.get(beIndex).toString();
            setBlocksQueue.add(Pair.of(pos.immutable(), be));

            beIndex++;
        }

        player.sendSystemMessage(Messages.of("blocks.start", setBlocksQueue.size()));

        //? if forge {
        /*var gameBus = MinecraftForge.EVENT_BUS;
        *///?} else {
        var gameBus = NeoForge.EVENT_BUS;
        //?}
        MutableObject<Object> eventListener = new MutableObject<>();
        eventListener.setValue(new Object() {
            final int initialValue = setBlocksQueue.size();
            int threshold = 1;

            @SubscribeEvent
            //? if <=1.20.1 {
            /*public void onLevelTick(TickEvent.LevelTickEvent event) {
                if (event.phase != TickEvent.Phase.END || !event.level.equals(player.level())) {
                    return;
                }
                while (event.haveTime() && !setBlocksQueue.isEmpty()) {
            *///?} else {
            public void onLevelTick(LevelTickEvent.Post event) {
                if (!event.getLevel().equals(player.level())) {
                    return;
                }
                while (event.hasTime() && !setBlocksQueue.isEmpty()) {
            //?}
                    var job = setBlocksQueue.poll();
                    var pos = job.getFirst();
                    var be = job.getSecond();
                    AllTheLeaks.LOGGER.info("Placing {} at {} {}", be, dimension, pos.toShortString());
                    String commandString = "execute in " + dimension + " run setblock " + pos.getX() + " " + pos.getY()
                            + " " + pos.getZ() + " " + be;
                    server.getCommands().performPrefixedCommand(
                            player.createCommandSourceStack().withSuppressedOutput(), commandString);
                }
                if (setBlocksQueue.isEmpty()) {
                    player.sendSystemMessage(Messages.of("blocks.done"));
                    gameBus.unregister(eventListener.getValue());
                } else {
                    if (setBlocksQueue.size() < initialValue * (1 - (threshold / 10.0))) {
                        player.sendSystemMessage(
                                Messages.of("blocks.left", setBlocksQueue.size()));
                        threshold++;
                    }
                }
            }
        });

        gameBus.register(eventListener.getValue());

        return 0;
    }

    //? if neoforge {
    public static int startTrackingChunks(CommandSourceStack source, int x, int z, @Nullable ServerLevel level) {
        if (level == null) {
            level = source.getLevel(); // Defaults to overworld if using server console
        }
        var chunkPos = new ChunkPos(x, z);
        var dimension = level.dimension();
        DebugChunkLoading.addTrackingChunk(dimension, chunkPos);
        source.sendSuccess(() -> Messages.of("chunks.track",
                Component.literal(chunkPos.toString()).withStyle(ChatFormatting.GREEN),
                Component.literal(getId(dimension).toString()).withStyle(ChatFormatting.YELLOW)), true);
        return 1;
    }

    public static int clearTrackingChunks(CommandSourceStack source) {
        DebugChunkLoading.clearTrackingChunks();
        source.sendSuccess(() -> Messages.of("chunks.clear"), true);
        return 1;
    }
    //?}

    /** @param canFindLeaks on a server not everybody can */
    private static int forceRefresh(CommandSourceStack source, boolean canFindLeaks) {
        var result = checkLeaking(source, true);
        if (result != 0 && canFindLeaks)
            FindLeaks.suggest(source);
        return result;
    }

    private interface FindLeaksCommand {
        int run(CommandSourceStack source, boolean keepDump, boolean confirmed, boolean force, boolean dominators);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> findLeaksOptions(LiteralArgumentBuilder<CommandSourceStack> command, FindLeaksCommand findLeaks, boolean force) {
        return findLeaksOptions(command, findLeaks, force, false)
                .then(findLeaksOptions(Commands.literal("dominators"), findLeaks, force, true));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> findLeaksOptions(LiteralArgumentBuilder<CommandSourceStack> command, FindLeaksCommand findLeaks, boolean force, boolean dominators) {
        return command.executes(cmd -> findLeaks.run(cmd.getSource(), true, false, force, dominators))
                .then(Commands.literal("confirm")
                        .executes(cmd -> findLeaks.run(cmd.getSource(), true, true, force, dominators)))
                .then(Commands.literal("delete_dump")
                        .executes(cmd -> findLeaks.run(cmd.getSource(), false, false, force, dominators))
                        .then(Commands.literal("confirm")
                                .executes(cmd -> findLeaks.run(cmd.getSource(), false, true, force, dominators))));
    }

    private static int findLeaksOnClient(CommandSourceStack source, boolean keepDump, boolean confirmed, boolean force, boolean dominators) {
        if (checkLeaking(source, true) == 0)
            return 0;
        return FindLeaks.run(source, Minecraft.getInstance(), 0, keepDump, confirmed ? null : riskOnClient(), force,
                dominators);
    }

    /** Who can lose the connection while the game is frozen, null when nobody can */
    @Nullable
    public static Component riskOnClient() {
        // In the main menu
        if (Minecraft.getInstance().getConnection() == null)
            return null;
        Component risk = null;
        var server = Minecraft.getInstance().getSingleplayerServer();
        if (server == null) {
            risk = Messages.of("risk.other_server");
        } else if (server.getPlayerCount() > 1) {
            risk = Messages.of("risk.other_players");
        }
        return risk;
    }

    private static int findLeaksOnServer(CommandSourceStack source, boolean keepDump, boolean confirmed, boolean force, boolean dominators) {
        if (checkLeaking(source, true) == 0)
            return 0;
        var server = source.getServer();
        var risk = server.getPlayerCount() == 0
                ? null
                : Messages.of("risk.players_online", server.getPlayerCount());
        return FindLeaks.run(source, server,
                server instanceof DedicatedServer dedicated ? dedicated.getMaxTickLength() : 0,
                keepDump, confirmed ? null : risk, force, dominators);
    }

    public static int checkLeaking(CommandSourceStack source, boolean shouldRunGc) {
        if (shouldRunGc) {
            LeakCheck.clearTemporaryData();
            if (runGc(source) == 0) {
                return 0;
            }
        }
        return checkLeaking(source::sendSystemMessage);
    }

    /** After a refresh, for those that have no command source */
    public static void refreshAndCheck(Consumer<Component> messageSink) {
        LeakCheck.clearTemporaryData();
        if (runGc(message -> messageSink.accept(message.copy().withStyle(ChatFormatting.RED))) != 0)
            checkLeaking(messageSink, true);
    }

    public static int checkLeaking(Consumer<Component> messageSink) {
        return checkLeaking(messageSink, false);
    }

    /** @param compact lists them in one message instead of one for each class */
    private static int checkLeaking(Consumer<Component> messageSink, boolean compact) {
        Trackable.clearNullReferences();

        // Events for logging

        AllTheLeaks.LOGGER.info("Logging events from checking leak");
        MemoryMonitor.getEventsSummary().forEach(AllTheLeaks.LOGGER::info);

        List<Component> lines = new ArrayList<>();
        List<String> found = new ArrayList<>();
        Trackable.getSummary().forEach((baseClazz, summaryMap) -> {
            if (summaryMap.isEmpty()) {
                return;
            }
            lines.add(Component.literal(Trackable.nameOf(baseClazz) + ":"));
            summaryMap.forEach((innerClazz, count) -> {
                var module = ATLProperties.get().verbose ? innerClazz.getModule() : null;
                var clazzName = Trackable.nameOf(innerClazz);
                found.add(clazzName + ": " + count);
                if (module != null) {
                    lines.add(Component.literal("- " + clazzName + " (" + module.getName() + "): " + count));
                } else {
                    lines.add(Component.literal("- " + clazzName + ": " + count));
                }
            });
        });
        if (lines.isEmpty()) {
            messageSink.accept(Messages.of("no_leak").withStyle(ChatFormatting.GREEN));
        } else {
            messageSink.accept(Messages.of("listing_leaks").withStyle(ChatFormatting.YELLOW));
            if (compact)
                messageSink.accept(Component.literal(String.join(", ", found)));
            else
                lines.forEach(messageSink);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int clearNativeImages(CommandSourceStack source) {
        if (!ATLProperties.get().debugNativeImage) {
            source.sendFailure(
                    Messages.of("native_images.disabled"));
            return 0;
        }
        AtomicInteger counter = new AtomicInteger();
        DebugNativeImage.NATIVE_IMAGES_TRACKER.forEach((k, v) -> {
            var setWithEmptyRef = Collections.synchronizedSet(new HashSet<DebugNativeImage.Value>());
            v.forEach(wr -> {
                var ref = wr.imageRef().get();
                if (ref == null) {
                    setWithEmptyRef.add(wr);
                }
            });
            if (!v.isEmpty() && setWithEmptyRef.size() == v.size()) {
                AllTheLeaks.LOGGER.info("Removed all NativeImages for key {}", k);
                if (k.useStbFree()) {
                    STBImage.nstbi_image_free(k.pixels());
                } else {
                    MemoryUtil.nmemFree(k.pixels());
                }
                setWithEmptyRef.forEach(wr -> {
                    counter.getAndIncrement();
                    AllTheLeaks.LOGGER.info("Printing stack trace for: {}", wr.description());
                    var reachedInit = false;
                    for (StackTraceElement trace : wr.stackTraceElements()) {
                        if (!reachedInit) {
                            reachedInit = trace.getMethodName().contains("init");
                        }
                        if (reachedInit) {
                            System.out.println("\tat " + trace.getClassName() + "." + trace.getMethodName() +
                                    "(" + trace.getFileName() + ":" + trace.getLineNumber() + ")");
                        }

                    }
                });
                v.clear();
            }
        });
        source.sendSuccess(() -> Messages.of("native_images.cleared", counter.get()), true);
        return 1;
    }

    public static int runGc(CommandSourceStack source) {
        return runGc(source::sendFailure);
    }

    private static int runGc(Consumer<Component> failures) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.executeBlocking(() -> server.saveEverything(true, true, true));
        }
        if (!MemoryMonitor.runExplicitGc()) {
            failures.accept(Messages.of("gc_disabled"));
            return 0;
        }
        return Command.SINGLE_SUCCESS;
    }
}
