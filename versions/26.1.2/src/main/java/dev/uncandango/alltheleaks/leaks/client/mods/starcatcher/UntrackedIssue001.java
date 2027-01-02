package dev.uncandango.alltheleaks.leaks.client.mods.starcatcher;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "starcatcher", versionRange = "[3.0,)", mixins = "main.StarcatcherLayerMixin", description = "Clears the player and the level of `FishRadarLayer` and `FishTrackerLayer` on client player clone and client level update, they only change while the HUD is visible", suspects = {
        "com.wdiscute.starcatcher.locators.FishRadarLayer#level",
        "com.wdiscute.starcatcher.locators.FishRadarLayer#player",
        "com.wdiscute.starcatcher.locators.FishTrackerLayer#level",
        "com.wdiscute.starcatcher.locators.FishTrackerLayer#player" })
public class UntrackedIssue001 {
}
