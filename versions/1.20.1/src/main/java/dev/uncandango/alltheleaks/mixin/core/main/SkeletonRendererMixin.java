package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.FaunaRenderContextAccessor;
import net.magister.liberanimalium.anim.rig.SkeletonSource;
import net.magister.liberanimalium.render.RenderContext;
import net.magister.liberanimalium.render.SkeletonRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkeletonRenderer.class, remap = false)
public class SkeletonRendererMixin implements UpdateableLevel<SkeletonRenderer<?>> {
    @Shadow
    @Final
    protected RenderContext<?> context;
    @Shadow
    private SkeletonSource<?> animator;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // Both are set again before the next entity is rendered
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.animator = null;
        ((FaunaRenderContextAccessor) this.context).atl$setAnimatable(null);
    }
}
