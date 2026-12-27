package dev.uncandango.alltheleaks.fix.client.mods.confluence_magic_lib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "confluence_magic_lib", versionRange = "*", mixins = "main.AmountIngredientMixin", description = "Copies the ingredient stacks in `AmountIngredient#getItems()` so the cached ones are not modified")
public class FixItemStackModification {
}
