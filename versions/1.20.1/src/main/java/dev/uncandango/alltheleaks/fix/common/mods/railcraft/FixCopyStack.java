package dev.uncandango.alltheleaks.fix.common.mods.railcraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "railcraft", versionRange = "*", mixins = {
        "main.DefaultRecipeWrapperMixin" }, description = "Copies the ingredient stacks in `DefaultRecipeWrapper#setRecipe()` so the cached ones are not modified")
public class FixCopyStack {
}
