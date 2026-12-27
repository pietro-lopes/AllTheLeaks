package dev.uncandango.alltheleaks.fix.common.mods.immersiveengineering;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "immersiveengineering", versionRange = "*", mixins = "main.VillagesTradelistMixin", description = "Uses the registries of the current server in the tag trades of `Villages$TradeListing` when there is no level")
public class FixPreferredTagStack {
}
