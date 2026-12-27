package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "jei", versionRange = "[19.8.4.113,19.23)", mixins = {
        "main.RecipeTransferButtonMixin", }, description = "Updates `RecipeTransferButton#player` and `RecipeTransferButton#parentContainer` on client player clone using `RecipeTransferButton#update()`")
public class UntrackedIssue003 {
}
