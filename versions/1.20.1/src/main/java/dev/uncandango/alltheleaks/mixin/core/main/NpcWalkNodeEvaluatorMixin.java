package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import noppes.npcs.ai.NpcWalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.ref.WeakReference;

// The NPC still asks for blocks of the region while it follows the path
@Mixin(NpcWalkNodeEvaluator.class)
public abstract class NpcWalkNodeEvaluatorMixin extends WalkNodeEvaluator {
    @Unique
    private WeakReference<PathNavigationRegion> atl$region;

    @Inject(method = "done", at = @At("TAIL"))
    private void atl$holdRegionWeakly(CallbackInfo ci) {
        atl$region = level == null ? null : new WeakReference<>(level);
        level = null;
    }

    @WrapMethod(method = "getCachedBlockType")
    private BlockPathTypes atl$useRegion(Mob mob, int x, int y, int z, Operation<BlockPathTypes> original) {
        // It is there while the path is calculated
        if (level != null)
            return original.call(mob, x, y, z);
        level = atl$getRegion(mob);
        try {
            return original.call(mob, x, y, z);
        } finally {
            level = null;
        }
    }

    @Unique
    private PathNavigationRegion atl$getRegion(Mob mob) {
        var region = atl$region == null ? null : atl$region.get();
        if (region == null) {
            // As large as the one of a path
            var range = (int) (mob.getAttributeValue(Attributes.FOLLOW_RANGE) + 8);
            var pos = mob.blockPosition();
            region = new PathNavigationRegion(mob.level(), pos.offset(-range, -range, -range),
                    pos.offset(range, range, range));
            atl$region = new WeakReference<>(region);
        }
        return region;
    }
}
