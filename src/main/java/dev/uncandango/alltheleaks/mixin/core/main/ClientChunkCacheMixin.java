package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientChunkCache.class)
public class ClientChunkCacheMixin {
    // With a lower render distance, the chunks out of range are left behind without being unloaded
    @ModifyExpressionValue(method = "updateViewRadius", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientChunkCache$Storage;inRange(II)Z"))
    private boolean atl$trackChunk(boolean inRange, @Local LevelChunk chunk) {
        if (!inRange)
            Trackable.startTracking(chunk);
        return inRange;
    }
}
