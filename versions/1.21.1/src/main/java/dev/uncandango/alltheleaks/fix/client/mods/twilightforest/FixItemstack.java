package dev.uncandango.alltheleaks.fix.client.mods.twilightforest;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "twilightforest", mixins = "main.ExanimateEssenceRepairExtensionMixin", versionRange = "[4.8,)", extraModDep = {
        "jei" }, extraModDepVersions = {
                "*" }, description = "Copies the ingredient stacks in `ExanimateEssenceRepairExtension#setRecipe()` so the cached ones are not modified")
public class FixItemstack {
}
