package dev.uncandango.alltheleaks.mixin.core.main;

import com.terraformersmc.biolith.impl.biome.DimensionBiomePlacement;
import dev.uncandango.alltheleaks.utils.WeakThreadLocal;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DimensionBiomePlacement.class, remap = false)
public class DimensionBiomePlacementMixin {
    @Shadow
    @Final
    @Mutable
    protected static ThreadLocal<ServerLevel> EVALUATING_WORLD;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void atl$holdLevelWeakly(CallbackInfo ci) {
        EVALUATING_WORLD = new WeakThreadLocal<>();
    }
}
