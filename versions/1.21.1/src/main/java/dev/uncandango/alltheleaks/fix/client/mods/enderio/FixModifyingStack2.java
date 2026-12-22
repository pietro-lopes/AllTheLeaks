package dev.uncandango.alltheleaks.fix.client.mods.enderio;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "enderio", mixins = "main.ShapedEntityStorageCategoryExtensionMixin", versionRange = "[8.0.0,)", extraModDep = {
        "jei" }, extraModDepVersions = { "*" })
public class FixModifyingStack2 {
}
