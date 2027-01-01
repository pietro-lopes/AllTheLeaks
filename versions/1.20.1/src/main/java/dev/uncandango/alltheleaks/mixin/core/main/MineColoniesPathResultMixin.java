package dev.uncandango.alltheleaks.mixin.core.main;

import com.minecolonies.core.entity.pathfinding.pathresults.PathResult;
import dev.uncandango.alltheleaks.leaks.common.mods.minecolonies.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PathResult.class, remap = false)
public abstract class MineColoniesPathResultMixin {
    @Inject(method = "cancel", at = @At("RETURN"))
    private void atl$releaseChunks(CallbackInfo ci) {
        try {
            UntrackedIssue001.onCancel((PathResult<?>) (Object) this);
        } catch (LinkageError ignored) {
            // The integrity check of the issue failed, the game goes on without the fix
        }
    }
}
