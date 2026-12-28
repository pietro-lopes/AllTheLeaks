//? if <=1.21.1 {
/*package dev.uncandango.alltheleaks.mixin.core.main;

import com.brandon3055.draconicevolution.client.render.entity.DraconicGuardianRenderer;
import com.brandon3055.draconicevolution.entity.guardian.DraconicGuardianEntity;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DraconicGuardianRenderer.DragonModel.class, remap = false)
public class DraconicGuardianModelMixin implements UpdateableLevel<DraconicGuardianRenderer.DragonModel> {
    @Shadow
    private DraconicGuardianEntity entity;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.entity = null;
    }
}
*///?}
