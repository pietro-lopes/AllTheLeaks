package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import mezz.jei.library.ingredients.IngredientManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = IngredientManager.class, remap = false)
public class JeiIngredientManagerMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        return IngredientManager.class;
    }
}
