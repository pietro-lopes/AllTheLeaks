package dev.uncandango.alltheleaks.fix.common.mods.sgjourney;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "sgjourney", versionRange = "[0.6.9,0.6.40)", mixins = { "main.CrystallizerRecipeCategoryMixin",
        "main.AdvancedCrystallizerRecipeCategoryMixin" })
public class FixItemStackCopy {
}
