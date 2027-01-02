package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "jei", versionRange = "[15.57.0.207,)", mixins = "main.BookmarkPreviewTooltipControllerMixin", description = "Clears `BookmarkPreviewTooltipController#lastScreen` on client level update and clone")
public class UntrackedIssue006 {
}
