package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.core.accessor.LevelChunkAccessor;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$RebindableTickingBlockEntityWrapper")
public class RebindableTickingBlockEntityWrapperMixin {
    // The class is missing `static`, nothing uses this. Java 18 and newer leave it out
    @Shadow(aliases = "f_156443_")
    @Final
    @Mutable
    LevelChunk this$0;

    // Only removed tickers get the null ticker, and they are never bound to a block entity again
    @Inject(method = "rebind", at = @At("TAIL"))
    private void atl$releaseChunk(TickingBlockEntity ticker, CallbackInfo ci) {
        if (ticker == LevelChunkAccessor.atl$getNullTicker())
            this.this$0 = null;
    }
}
