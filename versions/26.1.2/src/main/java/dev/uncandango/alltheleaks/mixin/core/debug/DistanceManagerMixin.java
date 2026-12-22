package dev.uncandango.alltheleaks.mixin.core.debug;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.diag.common.mods.minecraft.DebugChunkLoading;
import dev.uncandango.alltheleaks.mixin.TicketExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.Ticket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(TicketStorage.class)
public class DistanceManagerMixin {
    @Inject(method = "addTicket(JLnet/minecraft/server/level/Ticket;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/TicketStorage$ChunkUpdated;update(JIZ)V", ordinal = 1))
    private void logIfInBetween(long key, Ticket ticket, CallbackInfoReturnable<Boolean> cir) {
        if (DebugChunkLoading.hasNoTrackingChunks()) {
            AllTheLeaks.LOGGER.info("{} added at {}", ticket, ChunkPos.unpack(key));
            atl$printStackTrace(ticket, key);
        } else {
            var tracked = DebugChunkLoading.getAllTrackingChunks();
            var chunks = atl$inBetween(ticket, key, tracked);
            if (chunks.isEmpty())
                return;
            AllTheLeaks.LOGGER.info("{} was added at {} and may touch chunks: {}", ticket, ChunkPos.unpack(key),
                    StringUtils.join(chunks, ","));
            atl$printStackTrace(ticket, key);
        }
    }

    @Unique
    private void atl$printStackTrace(Ticket updatedTicket, long chunkPos) {
        AllTheLeaks.LOGGER.error(
                "Ticket %s at chunkpos %s with last pos at %s".formatted(updatedTicket,
                        ChunkPos.unpack(chunkPos).toString(),
                        DebugChunkLoading.lastBlockPos == BlockPos.ZERO ? "undefined"
                                : DebugChunkLoading.lastBlockPos.toShortString()),
                new IllegalStateException("StackTrace:"));
    }

    @Unique
    private List<ChunkPos> atl$inBetween(Ticket ticket, long ticketChunkPos, List<ChunkPos> chunkPositions) {
        var rangeToCheck = 45 - ticket.getTicketLevel();
        var touchedChunks = new ArrayList<ChunkPos>();
        if ((Object) ticket instanceof TicketExtension ticketExtension) {
            for (var chunk : chunkPositions) {
                if (ticketExtension.atl$isTouching(ticketChunkPos, chunk, rangeToCheck)) {
                    touchedChunks.add(chunk);
                }
            }
        }
        return touchedChunks;
    }
}
