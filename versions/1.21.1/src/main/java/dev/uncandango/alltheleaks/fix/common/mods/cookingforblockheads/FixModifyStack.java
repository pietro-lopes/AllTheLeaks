package dev.uncandango.alltheleaks.fix.common.mods.cookingforblockheads;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "cookingforblockheads", mixins = { "main.MilkJarItemProviderMixin", "main.CraftingOperationMixin",
        "main.SinkItemProviderMixin" }, versionRange = "*", description = "Copies the ingredient stacks in `MilkJarItemProvider`, `SinkItemProvider` and `CraftingOperation` so the cached ones are not modified")
public class FixModifyStack {
}
