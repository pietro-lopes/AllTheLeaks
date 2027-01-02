package dev.uncandango.alltheleaks.mixin.core.main;

import bond.thematic.api.content.ability.event.HookFacts;
import dev.uncandango.alltheleaks.leaks.common.mods.thematic.UntrackedIssue002;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HookFacts.class, remap = false)
public class HookFactsMixin {
    @Inject(method = "swingEnded", at = @At("TAIL"))
    private static void atl$clearPlayer(CallbackInfo ci) {
        try {
            UntrackedIssue002.clearPlayer();
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
