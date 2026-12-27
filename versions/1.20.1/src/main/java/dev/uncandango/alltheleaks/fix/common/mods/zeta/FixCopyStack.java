package dev.uncandango.alltheleaks.fix.common.mods.zeta;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "zeta", versionRange = "*", mixins = {
        "main.StackFixRecipeCrawlHandlerMixin" }, description = "Copies the ingredient stacks in `RecipeCrawlHandler#digest()` so the cached ones are not modified")
public class FixCopyStack {
}
