package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.client.mods.geckolib.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.model.GeoModel;

@Mixin(value = GeoModel.class, remap = false)
public class GeoModelMixin {
    @Inject(method = "handleAnimations", at = @At("HEAD"))
    private void atl$startAnimating(CallbackInfo ci) {
        try {
            UntrackedIssue001.startAnimating();
        } catch (LinkageError ignored) {
        }
    }

    @Inject(method = "handleAnimations", at = @At("RETURN"))
    private void atl$stopAnimating(CallbackInfo ci) {
        try {
            UntrackedIssue001.stopAnimating();
        } catch (LinkageError ignored) {
        }
    }
}
