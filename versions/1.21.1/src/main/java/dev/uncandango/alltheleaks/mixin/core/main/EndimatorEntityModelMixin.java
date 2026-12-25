package dev.uncandango.alltheleaks.mixin.core.main;

import com.teamabnormals.blueprint.core.endimator.entity.EndimatorEntityModel;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EndimatorEntityModel.class, remap = false)
public class EndimatorEntityModelMixin implements UpdateableLevel<EndimatorEntityModel<?>> {
    @Shadow
    protected Entity entity;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.entity = null;
    }
}
