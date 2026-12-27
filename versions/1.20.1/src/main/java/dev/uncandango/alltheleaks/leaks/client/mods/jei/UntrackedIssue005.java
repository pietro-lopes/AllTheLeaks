package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;

// JEI 15.74.0.234 removed the field
@Issue(modId = "jei", versionRange = "[15.59.0.210,15.74.0.234)", mixins = "main.RecipeTransferManagerMixin", description = "Clears `RecipeTransferManager#unsupportedContainers` on client player update")
public class UntrackedIssue005 {
}
