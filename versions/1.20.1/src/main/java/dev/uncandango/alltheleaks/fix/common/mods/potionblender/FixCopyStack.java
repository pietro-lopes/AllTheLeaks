package dev.uncandango.alltheleaks.fix.common.mods.potionblender;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "potionblender", versionRange = "*", mixins = { "main.BrewingCauldronJeiCategoryMixin",
        "main.BrewingCauldronRecipeMixin" }, description = "Copies the ingredient stacks in `BrewingCauldronJeiCategory#setRecipe()`, instead of modifying the cached ones when `BrewingCauldronRecipe` is created")
public class FixCopyStack {
}
