package dev.uncandango.alltheleaks.fix.common.mods.eternal_starlight;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "eternal_starlight", versionRange = "0.6.1", mixins = "main.ESBookUtilMixin", config = "disableEternalStarlightProgress", description = "Cancels `ESBookUtil#unlock()` to prevent the lag of the book progress")
public class FixLag {
}
