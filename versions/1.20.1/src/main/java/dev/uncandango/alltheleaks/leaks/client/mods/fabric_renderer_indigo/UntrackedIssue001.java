package dev.uncandango.alltheleaks.leaks.client.mods.fabric_renderer_indigo;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "fabric_renderer_indigo", versionRange = "*", mixins = "main.ChunkRenderInfoMixin", description = "Clears `ChunkRenderInfo#blockView` on release, each chunk building thread keeps its last one")
public class UntrackedIssue001 {
}
