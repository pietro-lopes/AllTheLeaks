package dev.uncandango.alltheleaks.mixin.core.debug;

import dev.uncandango.alltheleaks.AllTheLeaks;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

import static dev.uncandango.alltheleaks.diag.common.mods.minecraft.DebugChunkLoading.isTracking;

@Mixin(ChunkStatusTasks.class)
public class ChunkStatusTasksMixin {
    @Inject(method = "full", at = @At("HEAD"))
    private static void logPromotingToFull(WorldGenContext context, ChunkStep step,
            StaticCache2D<GenerationChunkHolder> chunks, ChunkAccess chunk,
            CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
        var chunkpos = chunk.getPos();
        if (isTracking(context.level().dimension(), chunkpos.pack())) {
            var holder = chunks.get(chunkpos.x(), chunkpos.z());
            AllTheLeaks.LOGGER.info("Promoting ({}) chunk {} to full",
                    holder.getClass().getSimpleName() + "@" + Integer.toHexString(holder.hashCode()), chunkpos);
        }
    }
}
