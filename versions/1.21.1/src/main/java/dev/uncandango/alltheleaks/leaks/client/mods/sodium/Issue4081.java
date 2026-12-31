package dev.uncandango.alltheleaks.leaks.client.mods.sodium;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(issueId = "#4081", modId = "sodium", versionRange = "[0.6.0,)", mixins = "main.LevelSliceMixin", description = "Makes `LevelSlice#reset` clear all 27 sections instead of 3, the idle chunk builders held unloaded chunks, for example through `LevelSlice#auxLightManager`")
public class Issue4081 {
}
