package dev.uncandango.alltheleaks.mixin.core.main;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import org.popcraft.chunky.Chunky;
import org.popcraft.chunky.ChunkyForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkyForge.class, remap = false)
public class ChunkyForgeMixin {
    @Shadow
    private Chunky chunky;

    // Not when the server is stopping, the tasks that end then still use it
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$forgetServer(CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ServerStoppedEvent.class,
                event -> chunky = null);
    }
}
