package dev.uncandango.alltheleaks.fix.common.mods.productivebees;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "productivebees", versionRange = "*", mixins = {
        "main.ProductiveBeeMixin" }, description = "Copies the ingredient stacks in `ProductiveBee#getBreedingItems()` so the cached ones are not modified")
public class FixItemStackCopy {
}
