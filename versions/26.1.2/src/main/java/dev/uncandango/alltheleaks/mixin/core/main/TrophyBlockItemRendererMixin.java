package dev.uncandango.alltheleaks.mixin.core.main;

import cy.jdkdigital.trophymanager.client.render.item.TrophyBlockItemRenderer;
import dev.uncandango.alltheleaks.leaks.client.mods.trophymanager.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrophyBlockItemRenderer.class, remap = false)
public class TrophyBlockItemRendererMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$trackRenderer(boolean onHead, CallbackInfo ci) {
        UntrackedIssue001.Renderers.add((TrophyBlockItemRenderer) (Object) this);
    }
}
