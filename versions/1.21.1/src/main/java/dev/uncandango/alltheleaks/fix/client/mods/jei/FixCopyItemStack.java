package dev.uncandango.alltheleaks.fix.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "jei", versionRange = "[19.19.6.235,19.70)", mixins = "main.SmithingCategoryExtensionMixin", description = "Copies the ingredient stacks in `SmithingCategoryExtension#setOutput()` so the cached ones are not modified")
public class FixCopyItemStack {
}
