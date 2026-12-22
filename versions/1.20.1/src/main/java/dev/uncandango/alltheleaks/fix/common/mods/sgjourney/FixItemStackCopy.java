package dev.uncandango.alltheleaks.fix.common.mods.sgjourney;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "sgjourney", versionRange = "*", mixins = { "main.CrystallizerRecipeCategoryMixin",
        "main.AdvancedCrystallizerRecipeCategoryMixin" })
public class FixItemStackCopy {
}
