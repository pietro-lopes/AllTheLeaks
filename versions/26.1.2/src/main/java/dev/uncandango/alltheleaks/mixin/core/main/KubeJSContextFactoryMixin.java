package dev.uncandango.alltheleaks.mixin.core.main;

import dev.latvian.mods.kubejs.script.KubeJSContextFactory;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.rhino.ContextFactory;
import dev.uncandango.alltheleaks.leaks.common.mods.kubejs.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KubeJSContextFactory.class, remap = false)
public class KubeJSContextFactoryMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void atl$trackServerFactory(ScriptManager manager, CallbackInfo ci) {
        if (manager.scriptType.isServer()) {
            UntrackedIssue001.ServerFactories.add((ContextFactory) (Object) this);
        }
    }
}
