package dev.uncandango.alltheleaks.mixin.core.main;

import de.johni0702.minecraft.bobby.FakeChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FakeChunk.class, remap = false)
public class FakeChunkMixin {
    @Inject(method = "setHeightmap(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/world/level/levelgen/Heightmap;)V", at = @At("HEAD"), cancellable = true)
    private void atl$copyHeightmap(Heightmap.Types type, Heightmap heightmap, CallbackInfo ci) {
        // Only the data, with a heightmap of its own
        ((LevelChunk) (Object) this).setHeightmap(type, heightmap.getRawData());
        ci.cancel();
    }
}
