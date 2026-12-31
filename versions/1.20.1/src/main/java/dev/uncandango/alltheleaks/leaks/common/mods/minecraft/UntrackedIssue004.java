package dev.uncandango.alltheleaks.leaks.common.mods.minecraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "minecraft", versionRange = "[1.20.1]", mixins = { "main.RebindableTickingBlockEntityWrapperMixin",
        "accessor.LevelChunkAccessor" }, description = "Clears `LevelChunk$RebindableTickingBlockEntityWrapper#this$0` when the ticker is removed, levels that don't tick keep these in `Level#blockEntityTickers`")
public class UntrackedIssue004 {
}
