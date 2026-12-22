package dev.uncandango.alltheleaks.fix.common.mods.cofh_core;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "cofh_core", versionRange = "*", mixins = { "main.IngredientWithCountMixin" })
public class FixItemStackCopy {
}
