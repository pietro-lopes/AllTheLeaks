package dev.uncandango.alltheleaks.mixin.core.main;

import com.crispytwig.naturalist.client.model.NaturalistEntityModel;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NaturalistEntityModel.class, remap = false)
public class NaturalistEntityModelMixin<E extends Entity> implements UpdateableLevel<NaturalistEntityModel<?>> {
    @Shadow
    private E animatedEntity;

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.animatedEntity = null;
    }
}
