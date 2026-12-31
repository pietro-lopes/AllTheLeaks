package dev.uncandango.alltheleaks.fix.client.mods.railcraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "railcraft", mixins = "main.DefaultRecipeWrapperMixin", versionRange = "[1.2.2,1.2.19)", extraModDep = {
        "jei" }, extraModDepVersions = {
                "*" }, description = "Copies the ingredient stacks in `DefaultRecipeWrapper#setRecipe()` so the cached ones are not modified")
public class FixModifyingStack {
}
