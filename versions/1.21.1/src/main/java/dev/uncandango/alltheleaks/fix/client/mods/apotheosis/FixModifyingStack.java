package dev.uncandango.alltheleaks.fix.client.mods.apotheosis;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "apotheosis", mixins = "main.PotionCharmExtensionMixin", versionRange = "(,8.4.0]", extraModDep = {
        "jei" }, extraModDepVersions = {
                "*" }, description = "Copies the ingredient stacks in `PotionCharmExtension#setRecipe()` so the cached ones are not modified")
public class FixModifyingStack {
}
