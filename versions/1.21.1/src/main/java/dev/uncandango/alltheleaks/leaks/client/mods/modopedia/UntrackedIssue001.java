package dev.uncandango.alltheleaks.leaks.client.mods.modopedia;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "modopedia", versionRange = "[1.1.11,)", mixins = {
        "main.EntityPageComponentMixin" }, description = "Recreates `EntityPageComponent#entity` on client level update")
public class UntrackedIssue001 {
}
