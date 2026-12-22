package dev.uncandango.alltheleaks.fix.common.mods.potionblender;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "potionblender", versionRange = "*", mixins = { "main.BrewingCauldronJeiCategoryMixin",
        "main.BrewingCauldronRecipeMixin" })
public class FixCopyStack {
}
