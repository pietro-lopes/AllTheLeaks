package dev.uncandango.alltheleaks.leaks.client.mods.geckolib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "geckolib", versionRange = "[4.8.5,)", mixins = "main.GeoModelMixin2", description = "Uses WeakReferences in the `GeoModel#applyMolangQueries()` of 4.8.5 and newer")
public class UntrackedIssue002 {
}
