package dev.uncandango.alltheleaks.mixin.core.main;

import cofh.lib.common.energy.EmptyEnergyStorage;
import cofh.lib.common.energy.EnergyStorageCoFH;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(value = EnergyStorageCoFH.class, remap = false)
public class EnergyStorageCoFHMixin {
    // The empty storage ignores its other setters the same way, it is shared by everything without energy
    @Inject(method = { "setCreative", "setEnabled" }, at = @At("HEAD"), cancellable = true)
    private void atl$ignoreIfEmpty(Supplier<Boolean> supplier, CallbackInfoReturnable<EnergyStorageCoFH> cir) {
        if ((Object) this instanceof EmptyEnergyStorage empty)
            cir.setReturnValue(empty);
    }
}
