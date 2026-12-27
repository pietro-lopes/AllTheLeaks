package dev.uncandango.alltheleaks.fix.common.mods.enderio;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "enderio", versionRange = "*", mixins = { "main.CountedIngredientMixin",
        "main.WrappedEnchanterRecipeMixin" }, description = "Copies the ingredient stacks in `CountedIngredient#getItems()` and `WrappedEnchanterRecipe#getLapis()` so the cached ones are not modified")
public class FixItemStackCopy {
}
