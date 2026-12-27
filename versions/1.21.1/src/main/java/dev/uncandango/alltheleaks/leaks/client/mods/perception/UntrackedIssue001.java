package dev.uncandango.alltheleaks.leaks.client.mods.perception;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "perception", versionRange = "[0,)", mixins = "main.TrailWrapperMixin", extraModDep = "octolib", extraModDepVersions = "[0.6.0.4,)", description = "Ends the trails of `TrailWrapper` when their entity is not in the current client level")
public class UntrackedIssue001 {
}
