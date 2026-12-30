package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "jei", versionRange = "[19.53,)", mixins = "main.BookmarkPreviewTooltipControllerMixin", description = "Clears `BookmarkPreviewTooltipController#lastScreen` on client level update and clone")
public class UntrackedIssue007 {
}
