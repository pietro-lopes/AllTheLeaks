package dev.uncandango.alltheleaks.fix.client.mods.nautec;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "nautec", mixins = "main.RecipeUtilsMixin", versionRange = "[0.2.9]", extraModDep = {
        "jei" }, extraModDepVersions = {
                "*" }, description = "Copies the ingredient stacks in `RecipeUtils#iWCToIngredientSaveCount()` so the cached ones are not modified")
public class FixModifyingStack {
}
