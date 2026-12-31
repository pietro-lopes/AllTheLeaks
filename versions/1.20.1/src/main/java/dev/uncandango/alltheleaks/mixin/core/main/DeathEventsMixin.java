package dev.uncandango.alltheleaks.mixin.core.main;

import de.maxhenkel.corpse.corelib.death.DeathEvents;
import dev.uncandango.alltheleaks.leaks.common.mods.corpse.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DeathEvents.class, remap = false)
public class DeathEventsMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$onCreated(CallbackInfo ci) {
        try {
            UntrackedIssue001.onCreated((DeathEvents) (Object) this);
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
