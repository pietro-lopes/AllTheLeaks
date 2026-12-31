package dev.uncandango.alltheleaks.feature.common.mods.minecraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "minecraft", issueId = "Disable Search Tree", versionRange = "[1.21.1]", mixins = {
        "main.ClientPacketListenerMixin2" }, config = "disableSearchTree", configActivated = false, description = "Stops the client from updating the search tree of the recipe book when it receives the recipes")
public class DisableSearchTree {
}
