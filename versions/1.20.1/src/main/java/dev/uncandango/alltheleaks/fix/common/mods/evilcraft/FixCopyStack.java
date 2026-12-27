package dev.uncandango.alltheleaks.fix.common.mods.evilcraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "evilcraft", versionRange = "*", mixins = {
        "main.RecipeFluidContainerCombinationMixin" }, description = "Copies the result of `RecipeFluidContainerCombination#getResultItem()` so the one of the recipe is not modified")
public class FixCopyStack {
}
