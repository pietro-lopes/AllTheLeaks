package dev.uncandango.alltheleaks.mixin.core.accessor;

import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelChunk.class)
public interface LevelChunkAccessor {
    @Accessor("NULL_TICKER")
    static TickingBlockEntity atl$getNullTicker() {
        return null;
    }
}
