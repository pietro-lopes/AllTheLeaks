package dev.uncandango.alltheleaks.fix.common.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "jei", versionRange = "*", mixins = { "main.SmithingCategoryExtensionMixin",
        "main.NormalizedTypedItemStackMixin",
        "main.IngredientSetMixin" }, description = "Copies the ingredient stacks in `SmithingCategoryExtension`, `NormalizedTypedItemStack` and `IngredientSet` so the cached ones are not modified")
public class FixItemStackCopy {
}
