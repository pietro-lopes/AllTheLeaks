package dev.uncandango.alltheleaks.fix.common.mods.ars_elemental;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "ars_elemental", versionRange = "*", mixins = {
        "main.ElementalUpgradeRecipeCategoryMixin" }, description = "Copies the ingredient stacks in `ElementalUpgradeRecipeCategory#setRecipe()` so the cached ones are not modified")
public class FixCopyStack {
}
