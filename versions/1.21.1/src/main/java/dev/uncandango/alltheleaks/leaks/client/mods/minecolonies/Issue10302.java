package dev.uncandango.alltheleaks.leaks.client.mods.minecolonies;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "minecolonies", issueId = "#10302", versionRange = "[1.1.701-1.21.1-snapshot,1.1.814-1.21.1-snapshot]", mixins = {
        "main.GenericRecipeMixin",
        "main.JobBasedRecipeCategoryMixin" }, extraModDep = "jei", extraModDepVersions = "[19.16.4.168,)", description = "Recreates the citizen of `JobBasedRecipeCategory` and the required entity of `GenericRecipe` on level update")
public class Issue10302 {

}
