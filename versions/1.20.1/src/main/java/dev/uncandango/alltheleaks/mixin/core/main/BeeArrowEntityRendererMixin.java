package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.animal.Bee;
import net.sweenus.simplybows.client.renderer.BeeArrowEntityRenderer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BeeArrowEntityRenderer.class, remap = false)
public class BeeArrowEntityRendererMixin implements UpdateableLevel<BeeArrowEntityRenderer> {
    @Shadow
    private Bee renderBee;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // The mod only replaces it when the next arrow is rendered
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.renderBee = null;
    }
}
