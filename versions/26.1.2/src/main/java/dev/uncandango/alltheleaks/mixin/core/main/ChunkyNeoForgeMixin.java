package dev.uncandango.alltheleaks.mixin.core.main;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.popcraft.chunky.Chunky;
import org.popcraft.chunky.ChunkyNeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkyNeoForge.class)
public class ChunkyNeoForgeMixin {
    @Shadow
    private Chunky chunky;

    // Not when the server is stopping, the tasks that end then still use it
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$forgetServer(CallbackInfo ci) {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> chunky = null);
    }
}
