package dev.uncandango.alltheleaks.fix.client.mods.neoforge;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(issueId = "#2254", modId = "neoforge", versionRange = "[21.,21.1.170]", mixins = { "main.RegistryManagerMixin",
        "main.ClientPayloadHandlerMixin" }, description = "Stops the client from applying the registry snapshot in singleplayer")
public class FixSnapshotAgain {
}
