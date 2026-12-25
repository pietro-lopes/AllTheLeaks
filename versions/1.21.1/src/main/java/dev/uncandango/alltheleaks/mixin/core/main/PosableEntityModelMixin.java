package dev.uncandango.alltheleaks.mixin.core.main;

import com.cobblemon.mod.common.client.render.models.blockbench.PosableEntityModel;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.RenderContext;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PosableEntityModel.class, remap = false)
public class PosableEntityModelMixin implements UpdateableLevel<PosableEntityModel<?>> {
    @Shadow
    @Final
    private RenderContext context;

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // The models of the species share this context. It is filled again before each entity is rendered
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.context.pop(RenderContext.Companion.getENTITY());
        this.context.pop(RenderContext.Companion.getPOSABLE_STATE());
    }
}
