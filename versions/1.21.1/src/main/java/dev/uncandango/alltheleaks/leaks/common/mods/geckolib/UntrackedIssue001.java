package dev.uncandango.alltheleaks.leaks.common.mods.geckolib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "geckolib", versionRange = "*", mixins = "main.SingletonGeoAnimatableMixin", description = "Stops `SingletonGeoAnimatable#registerSyncedAnimatable()` from registering entities and block entities")
public class UntrackedIssue001 {
}
