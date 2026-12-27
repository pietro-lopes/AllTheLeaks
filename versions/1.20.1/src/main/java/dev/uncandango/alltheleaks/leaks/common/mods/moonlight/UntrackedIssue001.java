package dev.uncandango.alltheleaks.leaks.common.mods.moonlight;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "moonlight", versionRange = "[1.20-2.13.32,)", mixins = "main.FakeLevelManagerMixin", description = "Copies the levels on `FakeLevelManager#invalidateAll()` before the map is cleared, so they are properly returned")
public class UntrackedIssue001 {
}
