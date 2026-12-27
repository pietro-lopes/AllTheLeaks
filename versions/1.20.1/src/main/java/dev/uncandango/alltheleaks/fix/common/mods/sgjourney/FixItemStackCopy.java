package dev.uncandango.alltheleaks.fix.common.mods.sgjourney;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "sgjourney", versionRange = "[0.6.9,0.6.40)", mixins = { "main.CrystallizerRecipeCategoryMixin",
        "main.AdvancedCrystallizerRecipeCategoryMixin" }, description = "Copies the ingredient stacks in `CrystallizerRecipeCategory#setRecipe()` and `AdvancedCrystallizerRecipeCategory#setRecipe()` so the cached ones are not modified")
public class FixItemStackCopy {
}
