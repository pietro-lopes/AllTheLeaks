package dev.uncandango.alltheleaks.fix.common.mods.theurgy_kubejs;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "theurgy_kubejs", versionRange = "[1.5.1]", mixins = "main.TheurgyRecipeSchemaMixin", description = "Makes the first input key of `TheurgyRecipeSchema` optional")
public class FixRecipeSchema {
}
