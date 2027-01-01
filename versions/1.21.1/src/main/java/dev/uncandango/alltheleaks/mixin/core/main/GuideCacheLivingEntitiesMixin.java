package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.client.mods.woot_revived.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Pseudo
@Mixin(targets = "wootrevived.woot.events.client.GuideCacheLivingEntities", remap = false)
public class GuideCacheLivingEntitiesMixin {
    @Inject(method = "getLivingEntities", at = @At("HEAD"))
    private static void atl$createEntities(CallbackInfoReturnable<Map<?, ?>> cir) {
        try {
            UntrackedIssue001.createEntities();
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
