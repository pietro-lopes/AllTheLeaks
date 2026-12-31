package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.feature.client.mods.jei.ClearPluginFields;
import mezz.jei.api.IModPlugin;
import mezz.jei.library.startup.JeiStarter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = JeiStarter.class, remap = false)
public class JeiStarterMixin {
    @Shadow
    @Final
    private List<IModPlugin> plugins;

    @Inject(method = "start", at = @At("HEAD"))
    private void atl$rememberInitialFields(CallbackInfo ci) {
        ClearPluginFields.rememberInitial(this.plugins);
    }

    // JEI can start again right after this
    @Inject(method = "stop", at = @At("RETURN"))
    private void atl$clearPluginFields(CallbackInfo ci) {
        ClearPluginFields.clear(this.plugins);
    }
}
