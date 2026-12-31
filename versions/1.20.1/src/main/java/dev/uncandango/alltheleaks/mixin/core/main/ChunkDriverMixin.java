package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.common.mods.lostcities.UntrackedIssue001;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mcjty.lostcities.worldgen.ChunkDriver", remap = false)
public class ChunkDriverMixin {
    // The mod sets the previous chunk again when it finishes one, which is null for the outermost
    @Inject(method = "setPrimer", at = @At("TAIL"))
    private void atl$clearCache(LevelAccessor region, ChunkAccess primer, CallbackInfo ci) {
        if (primer != null)
            return;
        try {
            UntrackedIssue001.clearCache(this);
        } catch (LinkageError ignored) {
            // The integrity check of the issue failed, the game goes on without the fix
        }
    }
}
