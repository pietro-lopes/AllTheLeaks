package dev.uncandango.alltheleaks.leaks.common.mods.minecraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "minecraft", versionRange = "[1.21.1]", mixins = "main.DebugSampleSubscriptionTrackerMixin", description = "Removes the requests of `DebugSampleSubscriptionTracker` after they are handled, they keep the player")
public class UntrackedIssue003 {
}
