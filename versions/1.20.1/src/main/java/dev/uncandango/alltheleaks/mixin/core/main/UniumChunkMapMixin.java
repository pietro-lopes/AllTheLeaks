package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.common.mods.unium.UntrackedIssue001;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.util.thread.BlockableEventLoop;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public class UniumChunkMapMixin {
    @Shadow
    @Final
    private BlockableEventLoop<Runnable> mainThreadExecutor;

    // After the close, the lane can still be used to finish the chunks
    @Inject(method = "close", at = @At("RETURN"))
    private void atl$removeLane(CallbackInfo ci) {
        try {
            UntrackedIssue001.removeLane(this.mainThreadExecutor);
        } catch (LinkageError ignored) {
            // The integrity check of the issue failed, the mod is left as it is
        }
    }
}
