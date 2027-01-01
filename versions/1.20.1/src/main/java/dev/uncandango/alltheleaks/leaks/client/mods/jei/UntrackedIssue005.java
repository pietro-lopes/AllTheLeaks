package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;

// JEI 15.35.0.175 added the field and 15.74.0.234 removed it
@Issue(modId = "jei", versionRange = "[15.35.0.175,15.74.0.234)", mixins = "main.RecipeTransferManagerMixin", description = "Clears `RecipeTransferManager#unsupportedContainers` on client player update")
public class UntrackedIssue005 {
}
