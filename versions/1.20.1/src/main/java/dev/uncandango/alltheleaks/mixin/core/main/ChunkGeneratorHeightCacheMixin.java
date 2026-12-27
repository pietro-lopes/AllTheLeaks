package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.uncandango.alltheleaks.leaks.common.mods.structurify.UntrackedIssue001;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.faboslav.structurify.common.world.level.chunk.ChunkGeneratorHeightCache", remap = false)
public class ChunkGeneratorHeightCacheMixin {
    // The initial value of the thread local
    @ModifyReturnValue(method = "lambda$static$0", at = @At("RETURN"))
    private static Map<?, ?> atl$trackCache(Map<?, ?> original) {
        UntrackedIssue001.track(original);
        return original;
    }
}
