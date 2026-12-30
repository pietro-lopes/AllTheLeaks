package dev.uncandango.alltheleaks.leaks.client.mods.cyclopscore;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "cyclopscore", versionRange = "[1.30.5,)", mixins = "main.ItemStackBlockEntityRendererBaseMixin", description = "Clears `ItemStackBlockEntityRendererBase#blockEntity` when the client level changes")
public class UntrackedIssue001 {
}
