package dev.uncandango.alltheleaks.fix.client.mods.enderio;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "enderio", mixins = "main.ShapedEntityStorageCategoryExtensionMixin", versionRange = "[8.0.0,)", extraModDep = {
        "jei" }, extraModDepVersions = {
                "*" }, description = "Copies the ingredient stacks in `ShapedEntityStorageCategoryExtension#setRecipe()` so the cached ones are not modified")
public class FixModifyingStack2 {
}
