package dev.uncandango.alltheleaks.mixin.core.main;

import com.minecolonies.core.entity.pathfinding.pathjobs.AbstractPathJob;
import dev.uncandango.alltheleaks.leaks.common.mods.minecolonies.UntrackedIssue001;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractPathJob.class, remap = false)
public abstract class MineColoniesPathJobMixin {
    @Inject(method = "call()Lnet/minecraft/world/level/pathfinder/Path;", at = @At("RETURN"))
    private void atl$releaseChunks(CallbackInfoReturnable<Path> cir) {
        try {
            UntrackedIssue001.releaseChunks((AbstractPathJob) (Object) this);
        } catch (LinkageError ignored) {
            // The integrity check of the issue failed, the game goes on without the fix
        }
    }
}
