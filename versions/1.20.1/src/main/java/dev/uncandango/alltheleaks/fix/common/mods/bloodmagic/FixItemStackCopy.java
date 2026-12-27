package dev.uncandango.alltheleaks.fix.common.mods.bloodmagic;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "bloodmagic", versionRange = "*", mixins = {
        "main.ARCRecipeCategoryMixin" }, description = "Copies the ingredient stacks in `ARCRecipeCategory#setRecipe()` so the cached ones are not modified")
public class FixItemStackCopy {
}
