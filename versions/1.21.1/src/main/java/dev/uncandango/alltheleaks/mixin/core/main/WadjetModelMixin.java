package dev.uncandango.alltheleaks.mixin.core.main;

import com.github.L_Ender.cataclysm.client.model.entity.Wadjet_Model;
import com.github.L_Ender.lionfishapi.client.model.tools.DynamicChain;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Wadjet_Model.class, remap = false)
public class WadjetModelMixin implements UpdateableLevel<Wadjet_Model> {
    @Shadow
    private DynamicChain tail;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.tail = null;
    }
}
