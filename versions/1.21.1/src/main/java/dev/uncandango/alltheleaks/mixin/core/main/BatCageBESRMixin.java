package dev.uncandango.alltheleaks.mixin.core.main;

import de.teamlapen.vampirism.client.renderer.blockentity.BatCageBESR;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ambient.Bat;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BatCageBESR.class, remap = false)
public class BatCageBESRMixin implements UpdateableLevel<BatCageBESR> {
    @Shadow
    private Bat bat;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // It creates another one when it is null
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.bat = null;
    }
}
