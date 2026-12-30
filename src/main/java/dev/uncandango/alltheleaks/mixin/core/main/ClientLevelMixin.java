package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    // After a teleport the old chunks are out of range, so they are not dropped with an unload event.
    // They stay until a new chunk takes their place, which only calls this
    @Inject(method = "unload", at = @At("HEAD"))
    private void atl$trackChunk(LevelChunk chunk, CallbackInfo ci) {
        Trackable.startTracking(chunk);
    }
}
