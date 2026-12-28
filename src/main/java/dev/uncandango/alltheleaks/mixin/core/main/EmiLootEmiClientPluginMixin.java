//? if <=1.21.1 {
/*package dev.uncandango.alltheleaks.mixin.core.main;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.CompletableFuture;

@Pseudo
@Mixin(targets = "fzzyhmstrs.emi_loot.emi.EmiClientPlugin", remap = false)
public class EmiLootEmiClientPluginMixin {
    @Shadow
    private static CompletableFuture<?> mobFuture;

    // The future is created again by `initialize` before every `register`
    @Inject(method = "register", at = @At("RETURN"))
    private void clearMobFuture(CallbackInfo ci) {
        mobFuture = null;
    }
}
*///?}
