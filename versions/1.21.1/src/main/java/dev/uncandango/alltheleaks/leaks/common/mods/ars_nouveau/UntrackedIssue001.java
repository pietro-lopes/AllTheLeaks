package dev.uncandango.alltheleaks.leaks.common.mods.ars_nouveau;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "ars_nouveau", versionRange = "[5.0.12,5.2.2]", mixins = "main.CasterTomeRegistryMixin", description = "Rework lambda to not leak level on `CasterTomeRegistry#reloadTomeData`")
public class UntrackedIssue001 {
}
