package dev.uncandango.alltheleaks.leaks.client.mods.corpse;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "corpse", versionRange = "[1.20.1-1.0.3,)", mixins = "main.CorpseRendererMixin", description = "Clears `CorpseRenderer#players/skeletons` on client level update", suspects = {
        "de.maxhenkel.corpse.entities.CorpseRenderer#players",
        "de.maxhenkel.corpse.entities.CorpseRenderer#skeletons" })
public class UntrackedIssue001 {
}
