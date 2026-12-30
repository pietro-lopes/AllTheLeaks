package dev.uncandango.alltheleaks.leaks.client.mods.presencefootsteps;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "presencefootsteps", versionRange = "[1.21.1-1.12.0-beta.1,)", mixins = "main.DelayedSoundPlayerMixin", description = "Clears `DelayedSoundPlayer#pending` on client level update and clone")
public class UntrackedIssue001 {
}
