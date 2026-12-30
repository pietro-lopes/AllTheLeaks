package dev.uncandango.alltheleaks.leaks.client.mods.citadel;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "citadel", versionRange = "[2.7.6,)", mixins = "main.CitadelModelAnimatorMixin", description = "Clears `ModelAnimator#entity` when the client level changes")
public class UntrackedIssue001 {
}
