package dev.uncandango.alltheleaks.fix.common.mods.cofh_core;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "cofh_core", versionRange = "*", mixins = {
        "main.IngredientWithCountMixin" }, description = "Copies the ingredient stacks in `IngredientWithCount#getItems()` so the cached ones are not modified")
public class FixItemStackCopy {
}
