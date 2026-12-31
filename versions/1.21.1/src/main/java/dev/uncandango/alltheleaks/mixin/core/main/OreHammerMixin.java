package dev.uncandango.alltheleaks.mixin.core.main;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = { "net.allthemods.alltheores.items.OreHammer",
        "net.allthemods.alltheores.content.items.OreHammer" }, remap = false)
public class OreHammerMixin {
    @ModifyVariable(method = "getCraftingRemainingItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), argsOnly = true, require = 0)
    private ItemStack atl$safeCopyStack(ItemStack itemStack) {
        return itemStack.copy();
    }
}
