package dev.uncandango.alltheleaks.leaks.common.mods.geckolib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "geckolib", versionRange = "[4.4.8,)", mixins = "main.GeckoLibNetworkMixin", description = "Stops `GeckoLibNetwork#registerSyncedAnimatable()` from registering entities and block entities",
        suspects = "software.bernie.geckolib.network.GeckoLibNetwork#SYNCED_ANIMATABLES")
public class UntrackedIssue001 {
}
