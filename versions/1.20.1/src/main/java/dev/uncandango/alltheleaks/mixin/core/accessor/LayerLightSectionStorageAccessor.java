package dev.uncandango.alltheleaks.mixin.core.accessor;

import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LayerLightSectionStorage.class)
public interface LayerLightSectionStorageAccessor {
    @Accessor("chunkSource")
    LightChunkGetter atl$getChunkSource();
}
