package dev.uncandango.alltheleaks.leaks.client.mods.easy_villagers;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "easy_villagers", versionRange = "[1.1.49+26.1.2,)", mixins = "main.ItemSpecialRendererBaseMixin", description = "Clears `ItemSpecialRendererBase#renderState`, where Entity Texture Features keeps the block entity, when the client level changes")
public class UntrackedIssue002 {
}
