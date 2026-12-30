package dev.uncandango.alltheleaks.leaks.client.mods.forge;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "forge", issueId = "neoforge-#3902", versionRange = "[47.2,)", mixins = "main.ClientChunkCacheUnloadMixin", description = "Posts the missing `ChunkEvent.Unload` for the client chunks left behind by a teleport or a lower render distance, and unloads the latter")
public class Issue3902 {
}
