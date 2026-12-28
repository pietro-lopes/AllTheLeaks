package dev.uncandango.alltheleaks.feature.common.mods.minecraft;

import com.mojang.brigadier.Command;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
//? if <=1.21.1 {
/*import net.minecraft.FileUtil;
import net.minecraft.resources.ResourceLocation;
*///?} else {
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FileUtil;
//?}
//? if forge {
/*import net.minecraftforge.common.world.ForgeChunkManager;
*///?} else {
import net.minecraft.nbt.NbtAccounter;
import net.neoforged.neoforge.common.world.chunk.TicketController;
//?}

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Issue(modId = "minecraft", issueId = "Backup save with loaded chunks only", versionRange = "[1.20.1,)", description = "Adds `/atl backup_with_loaded_chunks` to back up a save with only its loaded chunks, and `/atl load_chunks_from_backup` to load them again")
public class SaveWithLoadedChunks {
    //? if forge {
    /*private static final MethodHandle GET_CHUNKS = ReflectionHelper.getMethodFromClass(ChunkMap.class,
            ReflectionHelper.SRG_NAMES ? "m_140416_" : "getChunks", MethodType.methodType(Iterable.class), false);
    private static final MethodHandle CHECK_LOCK = ReflectionHelper.getMethodFromClass(
            LevelStorageSource.LevelStorageAccess.class, ReflectionHelper.SRG_NAMES ? "m_78313_" : "checkLock",
            MethodType.methodType(void.class), false);
    private static final VarHandle STORAGE_SOURCE = ReflectionHelper.getFieldFromClass(MinecraftServer.class,
            ReflectionHelper.SRG_NAMES ? "f_129744_" : "storageSource", LevelStorageSource.LevelStorageAccess.class,
            false);
    *///?} else {
    //? if 1.21.1 {
    /*private static final MethodHandle GET_CHUNKS = ReflectionHelper.getMethodFromClass(ChunkMap.class, "getChunks",
            MethodType.methodType(Iterable.class), false);
    *///?} else {
    private static final VarHandle VISIBLE_CHUNK_MAP = ReflectionHelper.getFieldFromClass(ChunkMap.class,
            "visibleChunkMap", Long2ObjectLinkedOpenHashMap.class, false);
    //?}
    private static final MethodHandle CHECK_LOCK = ReflectionHelper.getMethodFromClass(
            LevelStorageSource.LevelStorageAccess.class, "checkLock", MethodType.methodType(void.class), false);
    private static final VarHandle STORAGE_SOURCE = ReflectionHelper.getFieldFromClass(MinecraftServer.class,
            "storageSource", LevelStorageSource.LevelStorageAccess.class, false);
    //?}
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd_HH-mm-ss", Locale.ROOT);
    private static final UUID CHUNK_OWNER = UUID.fromString("fe2efb68-0207-4255-b2dd-02d197309304");

    //? if forge {
    /*public static void registerChunkLoader() {
        ForgeChunkManager.setForcedChunkLoadingCallback(AllTheLeaks.MOD_ID,
                (level, helper) -> helper.removeAllTickets(CHUNK_OWNER));
    }
    *///?} else {
    public static final TicketController ATL_CHUNKLOADER = new TicketController(
            //? if 1.21.1 {
            /*ResourceLocation.fromNamespaceAndPath(AllTheLeaks.MOD_ID, "chunkloader"),
            *///?} else {
            Identifier.fromNamespaceAndPath(AllTheLeaks.MOD_ID, "chunkloader"),
            //?}
            (level, helper) -> helper.removeAllTickets(CHUNK_OWNER));
    //?}

    @SuppressWarnings("unchecked")
    private static Iterable<ChunkHolder> getChunks(ChunkMap chunkMap) throws Throwable {
        //? if <=1.21.1 {
        /*return (Iterable<ChunkHolder>) GET_CHUNKS.invoke(chunkMap);
        *///?} else {
        return ((Long2ObjectLinkedOpenHashMap<ChunkHolder>) VISIBLE_CHUNK_MAP.get(chunkMap)).values();
        //?}
    }

    public static int loadChunksFromSaveFile(CommandSourceStack source) {
        var server = source.getServer();
        LevelStorageSource.LevelStorageAccess storage = (LevelStorageSource.LevelStorageAccess) STORAGE_SOURCE
                .get(server);
        var worldDir = storage.getLevelPath(LevelResource.ROOT);

        var chunksFile = worldDir.resolve("alltheleaks_chunks.dat");

        var count = new AtomicInteger();
        if (Files.exists(chunksFile)) {
            try {
                //? if forge {
                /*var loadedChunksData = NbtIo.readCompressed(chunksFile.toFile());
                *///?} else {
                var loadedChunksData = NbtIo.readCompressed(chunksFile, NbtAccounter.unlimitedHeap());
                //?}
                //? if <=1.21.1 {
                /*for (var dimension : loadedChunksData.getAllKeys()) {
                    var id = ResourceLocation.tryParse(dimension);
                *///?} else {
                for (var dimension : loadedChunksData.keySet()) {
                    var id = Identifier.tryParse(dimension);
                //?}
                    var level = id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
                    if (level == null) {
                        AllTheLeaks.LOGGER.warn("Level {} was not found while trying to load chunks", dimension);
                    } else {
                        var listTickets = loadedChunksData.get(dimension);
                        if (listTickets instanceof ListTag lt) {
                            for (int i = 30; i <= 33; i++) {
                                for (var chunk : ((LongArrayTag) lt.get(i)).getAsLongArray()) {
                                    int x = ChunkPos.getX(chunk);
                                    int z = ChunkPos.getZ(chunk);
                                    var chunkPos = new ChunkPos(x, z);
                                    if (i <= 31) {
                                        //? if forge {
                                        /*ForgeChunkManager.forceChunk(level, AllTheLeaks.MOD_ID, CHUNK_OWNER, x, z, true,
                                                true);
                                        *///?} else {
                                        ATL_CHUNKLOADER.forceChunk(level, CHUNK_OWNER, x, z, true, true);
                                        //?}
                                        count.incrementAndGet();
                                        AllTheLeaks.LOGGER.debug("Chunkloaded {} from dimension {} is with ticket {}",
                                                chunkPos, dimension, i);
                                    }
                                    if (i == 33) {
                                        level.getBlockState(chunkPos.getMiddleBlockPosition(60));
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            source.sendFailure(Component.literal("No AllTheLeaks file with chunk info was found on this save."));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable(
                "Forceloaded %s chunks from backup. It will be unloaded when world is loaded again.", count.get()),
                false);
        return Command.SINGLE_SUCCESS;
    }

    public static int saveWorld(CommandSourceStack source) {
        var server = source.getServer();
        LevelStorageSource.LevelStorageAccess storage = (LevelStorageSource.LevelStorageAccess) STORAGE_SOURCE
                .get(server);
        var worldDir = storage.getLevelPath(LevelResource.ROOT);
        var worldName = storage.getLevelId();

        String fileName = LocalDateTime.now().format(FORMATTER) + "_" + worldName;

        try {
            FileUtil.createDirectoriesSafe(AllTheLeaks.getLocal());
        } catch (IOException ioexception) {
            throw new RuntimeException(ioexception);
        }

        try {
            CHECK_LOCK.invoke(storage);
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Error while invoking checkLock", e);
            return 0;
        }
        server.executeBlocking(() -> server.saveEverything(true, true, true));

        var ticketPerLevel = new CompoundTag();

        Map<Path, Set<String>> regionsToSave = new HashMap<>();
        for (var level : server.getAllLevels()) {
            try {
                Set<String> dimensionRegions = new HashSet<>();
                for (var chunkholder : getChunks(level.getChunkSource().chunkMap)) {
                    //? if <=1.20.1 {
                    /*var chunk = chunkholder.getLastAvailable();
                    *///?} else {
                    var chunk = chunkholder.getLatestChunk();
                    //?}
                    if (chunk == null)
                        continue;
                    //? if <=1.21.1 {
                    /*var dimension = level.dimension().location().toString();
                    var packedPos = chunk.getPos().toLong();
                    *///?} else {
                    var dimension = level.dimension().identifier().toString();
                    var packedPos = chunk.getPos().pack();
                    //?}
                    var chunkPos = chunk.getPos();
                    if (!ticketPerLevel.contains(dimension)) {
                        var taglist = new ListTag();
                        for (var i = 0; i < 47; i++) {
                            taglist.add(i, new LongArrayTag(new long[0]));
                        }
                        ticketPerLevel.put(dimension, taglist);
                    }
                    var positions = (LongArrayTag) ((ListTag) ticketPerLevel.get(dimension))
                            .get(chunkholder.getTicketLevel());
                    positions.addTag(positions.size(), LongTag.valueOf(packedPos));
                    dimensionRegions
                            .add(String.format(Locale.ROOT, "r.%d.%d", chunkPos.getRegionX(), chunkPos.getRegionZ()));
                }
                var dimensionPath = storage.getDimensionPath(level.dimension());
                if (!dimensionRegions.isEmpty() && Files.isDirectory(dimensionPath)) {
                    regionsToSave.put(dimensionPath.toRealPath(), dimensionRegions);
                }
            } catch (Throwable e) {
                AllTheLeaks.LOGGER.error("Error while reading the loaded chunks", e);
                return 0;
            }
        }

        var outputFile = getOutputFile(fileName);

        try {
            try (ZipOutputStream zipStream = new ZipOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(outputFile), 64 * 1024))) {
                Path relative = Paths.get(worldDir.toAbsolutePath().normalize().getFileName().toString());
                Path savePath = worldDir.toRealPath();

                String s1 = relative.resolve("alltheleaks_chunks.dat").toString().replace('\\', '/');
                ZipEntry zipentry = new ZipEntry(s1);
                zipStream.putNextEntry(zipentry);
                var byteStream = new ByteArrayOutputStream();
                NbtIo.writeCompressed(ticketPerLevel, byteStream);
                byteStream.writeTo(zipStream);
                zipStream.closeEntry();

                Files.walkFileTree(savePath, new SimpleFileVisitor<Path>() {
                    private static final Set<String> validFolders = Set.of("entities", "poi", "region");

                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                            throws IOException {
                        if (file.endsWith("session.lock") || file.equals(savePath.resolve("alltheleaks_chunks.dat"))) {
                            return FileVisitResult.CONTINUE;
                        } else {
                            if (file.getFileName().toString().startsWith("r.")) {
                                var parent1 = file.getParent();
                                if (validFolders.contains(parent1.getFileName().toString())) {
                                    var fullRegionFileName = file.getFileName().toString();
                                    var regionFileName = fullRegionFileName.substring(0,
                                            fullRegionFileName.lastIndexOf('.'));
                                    var validRegions = regionsToSave.get(parent1.getParent());
                                    if (validRegions == null || !validRegions.contains(regionFileName)) {
                                        return FileVisitResult.CONTINUE;
                                    }
                                }
                            }
                            String s1 = relative.resolve(savePath.relativize(file)).toString().replace('\\', '/');
                            ZipEntry zipentry = new ZipEntry(s1);
                            zipStream.putNextEntry(zipentry);
                            com.google.common.io.Files.asByteSource(file.toFile()).copyTo(zipStream);
                            zipStream.closeEntry();
                            return FileVisitResult.CONTINUE;
                        }
                    }
                });
            }
        } catch (IOException e) {
            AllTheLeaks.LOGGER.error("Error while trying to save world", e);
            throw new RuntimeException(e);
        }

        source.sendSuccess(() -> Component.literal("Backup with only loaded chunks saved at ./local/alltheleaks/"),
                true);
        return Command.SINGLE_SUCCESS;
    }

    private static Path getOutputFile(String name) {
        try {
            Files.createDirectories(AllTheLeaks.getLocal());
            return AllTheLeaks.getLocal().resolve(FileUtil.findAvailableName(AllTheLeaks.getLocal(), name, ".zip"));
        } catch (IOException e) {
            AllTheLeaks.LOGGER.error("Error while creating folder", e);
            throw new RuntimeException(e);
        }
    }
}
