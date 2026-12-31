package dev.uncandango.alltheleaks.leaks.client.mods.justdirethings;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "justdirethings", versionRange = "[1.5.1,1.5.3)", mixins = "main.InventoryHolderBERMixin", description = "Only replaces `InventoryHolderBER#mockPlayer` when the owner of the block is another player")
public class Issue316 {
}
