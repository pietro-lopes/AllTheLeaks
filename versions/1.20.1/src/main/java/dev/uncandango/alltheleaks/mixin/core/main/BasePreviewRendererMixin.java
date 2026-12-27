package dev.uncandango.alltheleaks.mixin.core.main;

import com.besson.endfield.renderer.pre.BasePreviewRenderer;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BasePreviewRenderer.class, remap = false)
public class BasePreviewRendererMixin<T extends BlockEntity> implements UpdateableLevel<BasePreviewRenderer<T>> {
    @Shadow
    private T fakeBe;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerToListener(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        // It is created again before each render of the preview
        this.fakeBe = null;
    }
}
