package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.client.mods.flywheel.UntrackedIssue002;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The mod is compiled against Flywheel 0.6, which does not have this class
@Pseudo
@Mixin(targets = "dev.engine_room.flywheel.lib.util.LevelAttached", remap = false)
public class LevelAttachedMixin {

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void cancelIfOldWorld(LevelAccessor level, CallbackInfoReturnable<Object> cir) {
        if (level instanceof ClientLevel cl
                && UntrackedIssue002.lastUnloadedLevelHash.get() == System.identityHashCode(cl)) {
            cir.setReturnValue(null);
        }
    }
}
