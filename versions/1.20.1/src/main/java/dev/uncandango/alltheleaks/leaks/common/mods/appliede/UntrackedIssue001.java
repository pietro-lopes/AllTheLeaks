package dev.uncandango.alltheleaks.leaks.common.mods.appliede;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "appliede", versionRange = "[0.14.3,)", mixins = "main.KnowledgeServiceMixin", description = "Registers the listeners of `KnowledgeService` weakly, there is one service for each ME grid")
public class UntrackedIssue001 {
}
