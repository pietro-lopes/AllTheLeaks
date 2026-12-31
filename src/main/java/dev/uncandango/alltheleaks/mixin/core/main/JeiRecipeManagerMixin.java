package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import mezz.jei.library.recipes.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = RecipeManager.class, remap = false)
public class JeiRecipeManagerMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        return RecipeManager.class;
    }
}
