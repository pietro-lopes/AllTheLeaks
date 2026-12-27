package dev.uncandango.alltheleaks.fix.client.mods.eternal_starlight;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "eternal_starlight", mixins = "main.EtherConversionCategoryMixin", versionRange = "*", description = "Copies the ingredient stacks in `EtherConversionCategory#setRecipe()` so the cached ones are not modified")
public class FixIngredient {
}
