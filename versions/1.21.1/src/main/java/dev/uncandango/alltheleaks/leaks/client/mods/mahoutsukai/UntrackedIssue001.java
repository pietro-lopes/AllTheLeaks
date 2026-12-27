package dev.uncandango.alltheleaks.leaks.client.mods.mahoutsukai;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "mahoutsukai", versionRange = "[1.21.0-v1.35.18,)", mixins = { "main.EntityEmiStackMixin",
        "main.ClarentEmiRecipeMixin" }, extraModDep = "emi", extraModDepVersions = "[1.1.14,)", description = "Recreates the entity of `EntityEmiStack` on client level update")
public class UntrackedIssue001 {

}
