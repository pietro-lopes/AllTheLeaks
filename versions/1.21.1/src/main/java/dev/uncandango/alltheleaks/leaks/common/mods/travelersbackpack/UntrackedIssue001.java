package dev.uncandango.alltheleaks.leaks.common.mods.travelersbackpack;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "travelersbackpack", versionRange = "[10.0.5,10.1.4)", mixins = "main.NeoForgeEventHandlerMixin", description = "Stops `NeoForgeEventHandler#playerClone()` from reviving the old player")
public class UntrackedIssue001 {
}
