package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.ChunkEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Forge has the same gap as <a href="https://github.com/neoforged/NeoForge/issues/3902">NeoForge #3902</a>, the event
 * is at the same places as in Fabric API
 */
@Mixin(ClientChunkCache.class)
public class ClientChunkCacheUnloadMixin {
    @Shadow
    @Final
    private ClientLevel level;

    // After a teleport the old chunks are out of range and are not dropped, they stay until a new one takes their place
    @Inject(method = "replaceWithPacketData", at = @At(value = "NEW", target = "net/minecraft/world/level/chunk/LevelChunk"))
    private void atl$postUnloadOfReplaced(CallbackInfoReturnable<LevelChunk> cir, @Local LevelChunk oldChunk) {
        if (oldChunk != null)
            MinecraftForge.EVENT_BUS.post(new ChunkEvent.Unload(oldChunk));
    }

    // The new storage leaves out the chunks out of range, but Minecraft doesn't unload them. The tickers of their block
    // entities held them
    @ModifyExpressionValue(method = "updateViewRadius", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientChunkCache$Storage;inRange(II)Z"))
    private boolean atl$unloadLeftOut(boolean inRange, @Local LevelChunk chunk) {
        if (!inRange) {
            MinecraftForge.EVENT_BUS.post(new ChunkEvent.Unload(chunk));
            this.level.unload(chunk);
        }
        return inRange;
    }
}
