package dev.uncandango.alltheleaks.leaks.client.mods.neoforge;

import dev.uncandango.alltheleaks.annotation.Issue;

// Limit the version range once NeoForge has its own fix, or the event is posted twice
@Issue(issueId = "#3902", modId = "neoforge", versionRange = "[21.,)", mixins = "main.ClientChunkCacheUnloadMixin", description = "Posts the missing `ChunkEvent.Unload` for the client chunks left behind by a teleport or a lower render distance, and unloads the latter")
public class Issue3902 {
}
