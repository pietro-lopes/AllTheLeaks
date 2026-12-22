package dev.uncandango.alltheleaks.mixin;

import net.minecraft.world.level.ChunkPos;

public interface TicketExtension {
    default boolean atl$isTouching(long ticketChunkPos, ChunkPos chunkpos, int range) {
        var key = ChunkPos.unpack(ticketChunkPos);
        return (chunkpos.x() > key.x() - range &&
                chunkpos.x() < key.x() + range) &&
                (chunkpos.z() > key.z() - range &&
                        chunkpos.z() < key.z() + range);
    }
}
