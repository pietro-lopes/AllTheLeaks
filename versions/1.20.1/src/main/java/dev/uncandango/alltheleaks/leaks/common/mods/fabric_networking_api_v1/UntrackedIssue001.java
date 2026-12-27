package dev.uncandango.alltheleaks.leaks.common.mods.fabric_networking_api_v1;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "fabric_networking_api_v1", versionRange = "(,1.3.14)", mixins = { "main.ServerPlayNetworkAddonMixin",
        "main.ServerPlayNetworkHandlerMixinSquared" }, description = "Stops fake players from starting a session on `ServerPlayNetworkAddon`")
public class UntrackedIssue001 {
}
