package dev.uncandango.alltheleaks.mixin.core.main;

import com.faboslav.structurify.common.world.level.chunk.ChunkGeneratorHeightCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.uncandango.alltheleaks.leaks.common.mods.structurify.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ChunkGeneratorHeightCache.class, remap = false)
public class ChunkGeneratorHeightCacheMixin {
    @WrapOperation(method = { "get",
            "put" }, at = @At(value = "INVOKE", target = "Ljava/lang/ThreadLocal;get()Ljava/lang/Object;"))
    private static Object atl$getClearableCache(ThreadLocal<?> instance, Operation<Object> original) {
        return UntrackedIssue001.getCache(() -> {
            var cache = original.call(instance);
            instance.remove();
            return cache;
        });
    }
}
