package dev.uncandango.alltheleaks.leaks.common.mods.accessories_compat_layer;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "accessories_compat_layer", versionRange = "[0.1.10,)", mixins = "main.DeathWrapperEventsImplMixin2", description = "Keeps only the drop rule overrides in `DeathWrapperEventsImpl`, instead of the last `DropRulesEvent` with its entity")
public class UntrackedIssue001 {
}
