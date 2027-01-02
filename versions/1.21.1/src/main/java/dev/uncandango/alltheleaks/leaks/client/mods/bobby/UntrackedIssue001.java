package dev.uncandango.alltheleaks.leaks.client.mods.bobby;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "bobby", versionRange = "[5.2.4,)", mixins = "main.FakeChunkMixin", suspects = "net.minecraft.world.level.levelgen.Heightmap#chunk", through = "bobby", description = "Copies the heightmaps of a chunk in `FakeChunk#setHeightmap`, a heightmap holds its chunk, so each fake chunk kept the real one")
public class UntrackedIssue001 {
}
