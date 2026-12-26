package dev.uncandango.alltheleaks.mixin.core.main;

import com.bobmowzie.mowziesmobs.client.model.entity.MowzieEntityModel;
import com.bobmowzie.mowziesmobs.client.model.tools.MMModelAnimator;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.MMModelAnimatorAccessor;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.ModelNagaAccessor;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MowzieEntityModel.class, remap = false)
public class MowzieEntityModelMixin implements UpdateableLevel<MowzieEntityModel<?>> {
    @Shadow
    @Final
    protected MMModelAnimator animator;

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        ((MMModelAnimatorAccessor) this.animator).atl$setEntity(null);
        // Not in a mixin of its own, its method would override this one
        if ((Object) this instanceof ModelNagaAccessor naga)
            naga.atl$setTail(null);
    }
}
