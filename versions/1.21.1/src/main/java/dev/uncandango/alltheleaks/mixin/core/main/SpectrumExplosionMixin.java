package dev.uncandango.alltheleaks.mixin.core.main;

import de.dafuqs.spectrum.blocks.boom.ExplosionWithStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(BlockBehaviour.class)
public class SpectrumExplosionMixin {
    // Spectrum sets it at the head of this method and only uses it inside of it. The client and the server share the
    // field, so it can already be the explosion of the other one
    @Inject(method = "onExplosionHit", at = @At("RETURN"))
    private void atl$clearExplosion(BlockState state, Level level, BlockPos pos, Explosion explosion,
            BiConsumer<ItemStack, BlockPos> dropConsumer, CallbackInfo ci) {
        if (ExplosionWithStack.spectrum$explosion == explosion)
            ExplosionWithStack.spectrum$explosion = null;
    }
}
