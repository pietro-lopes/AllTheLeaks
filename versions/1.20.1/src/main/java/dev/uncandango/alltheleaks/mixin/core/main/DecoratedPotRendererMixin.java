package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.client.mods.glow_up.UntrackedIssue001;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DecoratedPotRenderer.class)
public class DecoratedPotRendererMixin implements UpdateableLevel<DecoratedPotRenderer> {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        UntrackedIssue001.clearPot((DecoratedPotRenderer) (Object) this);
    }
}
