package dev.uncandango.alltheleaks.mixin.core.main;

import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.PathResult;
import dev.uncandango.alltheleaks.leaks.common.mods.citadel.UntrackedIssue003;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PathResult.class, remap = false)
public class PathResultMixin {
    // The thread that calculates the path is done here
    @Inject(method = "processCalculationResults", at = @At("TAIL"))
    private void atl$clearChunks(CallbackInfo ci) {
        try {
            UntrackedIssue003.clearChunks((PathResult<?>) (Object) this);
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
