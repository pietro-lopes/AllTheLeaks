package dev.uncandango.alltheleaks.mixin.core.main;

import com.ferreusveritas.dynamictrees.worldgen.CaveRootedTreeFeature;
import com.ferreusveritas.dynamictrees.worldgen.DynamicTreeFeature;
import dev.uncandango.alltheleaks.leaks.common.mods.dtt.UntrackedIssue001;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Only used with Dynamic Trees: Tweaks
@Mixin({ DynamicTreeFeature.class, CaveRootedTreeFeature.class })
public class DynamicTreeFeatureMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void atl$clearHydrationCache(FeaturePlaceContext<?> context, CallbackInfoReturnable<Boolean> cir) {
        try {
            UntrackedIssue001.clear();
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
