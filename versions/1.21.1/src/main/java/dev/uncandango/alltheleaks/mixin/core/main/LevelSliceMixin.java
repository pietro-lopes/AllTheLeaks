package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.LevelSlice", remap = false)
public class LevelSliceMixin {
    // The length is of one side of the cube of sections, the arrays have all of them
    @ModifyExpressionValue(method = "reset", at = @At(value = "FIELD", target = "Lnet/caffeinemc/mods/sodium/client/world/LevelSlice;SECTION_ARRAY_LENGTH:I"), require = 0)
    private int atl$allSections(int length) {
        return length * length * length;
    }
}
