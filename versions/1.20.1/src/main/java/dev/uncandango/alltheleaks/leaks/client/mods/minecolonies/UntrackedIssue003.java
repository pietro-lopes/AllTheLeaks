package dev.uncandango.alltheleaks.leaks.client.mods.minecolonies;

import dev.uncandango.alltheleaks.annotation.Issue;

// Only with mixins, the classes can't be loaded before there is a level
@Issue(modId = "minecolonies", versionRange = "(1.20.1-1.1.778-beta,)", extraModDep = "jei", extraModDepVersions = "*", mixins = {
        "main.JobBasedRecipeCategoryCacheMixin",
        "main.GenericRecipeCategoryCacheMixin" }, description = "Clears `JobBasedRecipeCategory#citizenCache` and `GenericRecipeCategory#entityCache` on client level update")
public class UntrackedIssue003 {
}
