package dev.uncandango.alltheleaks.mixin.core.main;

import com.illusivesoulworks.radiantgear.integration.dynamiclights.DynamicLightsModule;
import dev.uncandango.alltheleaks.leaks.common.mods.radiantgear.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DynamicLightsModule.CuriosLightSource.class, remap = false)
public class CuriosLightSourceMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$onCreated(CallbackInfo ci) {
        try {
            UntrackedIssue001.onCreated((DynamicLightsModule.CuriosLightSource) (Object) this);
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
