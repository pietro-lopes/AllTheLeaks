package dev.uncandango.alltheleaks.leaktest;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * {@code ChunkHolder#broadcastChanges} clears its changed flag after it asked the block entities for their data. One
 * that reports another change right then, like those of RFTools, leaves its section listed without the flag, and no
 * block change of that section is sent to the players again.
 */
class StuckSections {
    static void repair(Minecraft minecraft, BlockPos pos, String id) {
        var dimension = minecraft.level.dimension();
        var server = minecraft.getSingleplayerServer();
        server.execute(() -> {
            var chunkMap = server.getLevel(dimension).getChunkSource().chunkMap;
            Long2ObjectLinkedOpenHashMap<?> chunks = ObfuscationReflectionHelper.getPrivateValue(ChunkMap.class,
                    chunkMap, "f_140130_"); // visibleChunkMap
            var holder = (ChunkHolder) chunks.get(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
            if (holder == null)
                return;
            // hasChangedSections and changedBlocksPerSection
            Boolean hasChanged = ObfuscationReflectionHelper.getPrivateValue(ChunkHolder.class, holder, "f_140010_");
            if (hasChanged)
                return;
            ShortSet[] sections = ObfuscationReflectionHelper.getPrivateValue(ChunkHolder.class, holder, "f_140011_");
            for (int i = 0; i < sections.length; i++) {
                if (sections[i] == null)
                    continue;
                sections[i] = null;
                LeakTest.log("REPAIRED a section that was not sent any more, seen before " + id);
            }
        });
    }
}
