package dev.uncandango.alltheleaks.fix.common.mods.occultism;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "occultism", versionRange = "*", mixins = {
        "main.SoulGemItemMixin" }, description = "Stops the name and tooltip of `SoulGemItem` from adding an empty tag to stacks without one")
public class FixCreateTags {
}
