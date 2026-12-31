package dev.uncandango.alltheleaks.leaks.common.mods.cclayer;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "cclayer", versionRange = "[0.beta.18,)", mixins = "main.DeathWrapperEventsImplMixin", description = "Keeps only the drop rule overrides in `DeathWrapperEventsImpl`, instead of the last `DropRulesEvent` with its entity", suspects = "io.wispforest.cclayer.DeathWrapperEventsImpl#latestDropRules")
public class UntrackedIssue001 {
}
