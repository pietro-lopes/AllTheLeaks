package dev.uncandango.alltheleaks.fix.common.mods.alltheores;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "alltheores", mixins = "main.OreHammerMixin", versionRange = "*", description = "Copies the item stack in `OreHammer#getCraftingRemainingItem()` so the cached ones are not modified")
public class FixModifyStack {
}
