package dev.uncandango.alltheleaks.fix.common.mods.alchemylib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "alchemylib", versionRange = "*", mixins = "main.IngredientStackMixin", description = "Copies the ingredient stacks in `IngredientStack#toStacks()` so the cached ones are not modified")
public class FixItemStackCopy {
}
