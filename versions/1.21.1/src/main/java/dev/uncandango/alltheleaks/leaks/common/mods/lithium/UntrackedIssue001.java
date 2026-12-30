package dev.uncandango.alltheleaks.leaks.common.mods.lithium;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "lithium", versionRange = "[0.14.6,)", mixins = "main.LithiumLevelChunkMixin", description = "Unloaded chunks no longer replace the game event listeners of the chunk that was loaded again in their position")
public class UntrackedIssue001 {
}
