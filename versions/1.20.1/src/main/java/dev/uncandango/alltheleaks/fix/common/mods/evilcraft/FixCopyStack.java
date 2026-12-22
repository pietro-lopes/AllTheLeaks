package dev.uncandango.alltheleaks.fix.common.mods.evilcraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "evilcraft", versionRange = "*", mixins = { "main.RecipeFluidContainerCombinationMixin" })
public class FixCopyStack {
}
