package dev.uncandango.alltheleaks.mixin.core.main;

import com.hollingsworth.arsnouveau.client.renderer.entity.AmethystGolemRenderer;
import com.hollingsworth.arsnouveau.common.entity.AmethystGolem;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AmethystGolemRenderer.class, remap = false)
public class AmethystGolemRendererMixin implements UpdateableLevel<AmethystGolemRenderer> {
    @Shadow
    AmethystGolem golem;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.golem = null;
    }
}
