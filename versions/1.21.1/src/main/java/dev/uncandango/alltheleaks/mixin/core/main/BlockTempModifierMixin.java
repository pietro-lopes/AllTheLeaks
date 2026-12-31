package dev.uncandango.alltheleaks.mixin.core.main;

import com.momosoftworks.coldsweat.api.temperature.modifier.BlockTempModifier;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.function.Function;

@Mixin(value = BlockTempModifier.class, remap = false)
public class BlockTempModifierMixin {
    @Shadow
    Map<Long, ChunkAccess> chunks;

    // The dummy entities of a level are only used now and then, and keep the chunks until the next time
    @Inject(method = "calculate", at = @At("RETURN"))
    private void atl$clearChunks(CallbackInfoReturnable<Function<Double, Double>> cir) {
        this.chunks.clear();
    }
}
