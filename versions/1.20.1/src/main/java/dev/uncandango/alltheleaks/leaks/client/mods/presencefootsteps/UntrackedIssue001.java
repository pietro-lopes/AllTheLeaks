package dev.uncandango.alltheleaks.leaks.client.mods.presencefootsteps;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "presencefootsteps", versionRange = "[1.20.1-1.10.1,)", mixins = { "main.DelayedSoundPlayerMixin",
        "main.PFSolverMixin" }, description = "Clears `DelayedSoundPlayer#pending` and `PFSolver#associationCache` on client level update and clone")
public class UntrackedIssue001 {
}
