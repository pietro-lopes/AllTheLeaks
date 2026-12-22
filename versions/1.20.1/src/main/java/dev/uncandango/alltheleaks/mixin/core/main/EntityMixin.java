package dev.uncandango.alltheleaks.mixin.core.main;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = Entity.class, remap = false)
public class EntityMixin {

    @ModifyArg(method = "updateFluidHeightAndDoFluidPushing(Ljava/util/function/Predicate;)V", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/Object2ObjectArrayMap;<init>(I)V", ordinal = 0))
    private int atl$setCapToZero(int capacity) {
        return 0;
    }
}
