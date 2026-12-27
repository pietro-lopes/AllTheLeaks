package dev.uncandango.alltheleaks.fix.common.mods.gtceu;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "gtceu", versionRange = "*", mixins = {
        "main.SizedIngredientMixin" }, description = "Copies the array of ingredient stacks in `SizedIngredient#getItems()` so the cached one is not modified")
public class FixCopyStack {
}
