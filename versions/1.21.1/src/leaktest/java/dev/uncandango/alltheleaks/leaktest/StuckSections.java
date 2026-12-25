package dev.uncandango.alltheleaks.leaktest;

import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;

import java.lang.invoke.VarHandle;

/**
 * {@code ChunkHolder#broadcastChanges} clears its changed flag after it asked the block entities for their data. One
 * that reports another change right then, like those of RFTools, leaves its section listed without the flag, and no
 * block change of that section is sent to the players again.
 */
class StuckSections {
    private static final VarHandle VISIBLE_CHUNKS = ReflectionHelper.getFieldFromClass(ChunkMap.class,
            "visibleChunkMap", Long2ObjectLinkedOpenHashMap.class, false);
    private static final VarHandle HAS_CHANGED = ReflectionHelper.getFieldFromClass(ChunkHolder.class,
            "hasChangedSections", boolean.class, false);
    private static final VarHandle CHANGED_BLOCKS = ReflectionHelper.getFieldFromClass(ChunkHolder.class,
            "changedBlocksPerSection", ShortSet[].class, false);

    static void repair(Minecraft minecraft, BlockPos pos, String id) {
        var dimension = minecraft.level.dimension();
        var server = minecraft.getSingleplayerServer();
        server.execute(() -> {
            var chunks = (Long2ObjectLinkedOpenHashMap<?>) VISIBLE_CHUNKS.get(
                    server.getLevel(dimension).getChunkSource().chunkMap);
            var holder = (ChunkHolder) chunks.get(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
            if (holder == null || (boolean) HAS_CHANGED.get(holder))
                return;
            var sections = (ShortSet[]) CHANGED_BLOCKS.get(holder);
            for (int i = 0; i < sections.length; i++) {
                if (sections[i] == null)
                    continue;
                sections[i] = null;
                LeakTest.log("REPAIRED a section that was not sent any more, seen before " + id);
            }
        });
    }
}
