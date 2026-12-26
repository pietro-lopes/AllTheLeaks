package dev.uncandango.alltheleaks.mixin.core.main;

import dmr.DragonMounts.client.model.DragonModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.DoubleSupplier;

@Mixin(value = DragonModel.class, remap = false)
public class DragonModelMixin {
    // The variables are global and set again before each dragon is animated, so they don't need the dragon itself
    @ModifyArg(method = "applyMolangQueries", at = @At(value = "INVOKE", target = "Lsoftware/bernie/geckolib/loading/math/MathParser;setVariable(Ljava/lang/String;Ljava/util/function/DoubleSupplier;)V"), index = 1)
    private DoubleSupplier atl$dontKeepDragon(DoubleSupplier supplier) {
        double value = supplier.getAsDouble();
        return () -> value;
    }
}
