package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.client.mods.palladium.UntrackedIssue003;
import net.threetag.palladium.compat.geckolib.renderlayer.GeckoRenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GeckoRenderLayer.class, remap = false)
public class GeckoRenderLayerMixin {
    @Inject(method = { "render", "renderArm" }, at = @At("RETURN"))
    private void atl$clearCurrentEntity(CallbackInfo ci) {
        try {
            UntrackedIssue003.clear(this);
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
