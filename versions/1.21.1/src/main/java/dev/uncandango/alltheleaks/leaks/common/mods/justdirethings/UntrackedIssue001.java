package dev.uncandango.alltheleaks.leaks.common.mods.justdirethings;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "justdirethings", versionRange = "[1.0.0,)", mixins = "main.PlayerAccessorBEMixin", description = "Clears `PlayerAccessorBE#serverPlayer/playerHandlers` on player clone and ignores players that were removed")
public class UntrackedIssue001 {
}
