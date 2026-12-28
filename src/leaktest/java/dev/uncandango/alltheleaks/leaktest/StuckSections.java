package dev.uncandango.alltheleaks.leaktest;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
//? if forge {
/*import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
*///?} else {
import dev.uncandango.alltheleaks.utils.ReflectionHelper;

import java.lang.invoke.VarHandle;
//?}

/**
 * {@code ChunkHolder#broadcastChanges} clears its changed flag after it asked the block entities for their data. One
 * that reports another change right then, like those of RFTools, leaves its section listed without the flag, and no
 * block change of that section is sent to the players again.
 */
class StuckSections {
    //? if forge {
    /*private static Long2ObjectLinkedOpenHashMap<?> visibleChunks(ChunkMap chunkMap) {
        return ObfuscationReflectionHelper.getPrivateValue(ChunkMap.class, chunkMap, "f_140130_"); // visibleChunkMap
    }

    private static boolean hasChanged(ChunkHolder holder) {
        Boolean hasChanged = ObfuscationReflectionHelper.getPrivateValue(ChunkHolder.class, holder, "f_140010_"); // hasChangedSections
        return hasChanged;
    }

    private static ShortSet[] changedBlocks(ChunkHolder holder) {
        return ObfuscationReflectionHelper.getPrivateValue(ChunkHolder.class, holder, "f_140011_"); // changedBlocksPerSection
    }
    *///?} else {
    private static final VarHandle VISIBLE_CHUNKS = ReflectionHelper.getFieldFromClass(ChunkMap.class,
            "visibleChunkMap", Long2ObjectLinkedOpenHashMap.class, false);
    private static final VarHandle HAS_CHANGED = ReflectionHelper.getFieldFromClass(ChunkHolder.class,
            "hasChangedSections", boolean.class, false);
    private static final VarHandle CHANGED_BLOCKS = ReflectionHelper.getFieldFromClass(ChunkHolder.class,
            "changedBlocksPerSection", ShortSet[].class, false);

    private static Long2ObjectLinkedOpenHashMap<?> visibleChunks(ChunkMap chunkMap) {
        return (Long2ObjectLinkedOpenHashMap<?>) VISIBLE_CHUNKS.get(chunkMap);
    }

    private static boolean hasChanged(ChunkHolder holder) {
        return (boolean) HAS_CHANGED.get(holder);
    }

    private static ShortSet[] changedBlocks(ChunkHolder holder) {
        return (ShortSet[]) CHANGED_BLOCKS.get(holder);
    }
    //?}

    static void repair(Minecraft minecraft, BlockPos pos, String id) {
        var dimension = minecraft.level.dimension();
        var server = minecraft.getSingleplayerServer();
        server.execute(() -> {
            var chunks = visibleChunks(server.getLevel(dimension).getChunkSource().chunkMap);
            //? if <=1.21.1 {
            /*var holder = (ChunkHolder) chunks.get(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
            *///?} else {
            var holder = (ChunkHolder) chunks.get(ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4));
            //?}
            if (holder == null || hasChanged(holder))
                return;
            var sections = changedBlocks(holder);
            for (int i = 0; i < sections.length; i++) {
                if (sections[i] == null)
                    continue;
                sections[i] = null;
                LeakTest.log("REPAIRED a section that was not sent any more, seen before " + id);
            }
        });
    }
}
