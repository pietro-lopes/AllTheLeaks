package dev.uncandango.alltheleaks.leaks.common.mods.octolib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "octolib", versionRange = "[0.5.0.1,)", mixins = "main.OctoRenderManagerMixin", description = "Stops `OctoRenderManager#registerProvider()` from registering server side entities")
public class UntrackedIssue001 {
}
