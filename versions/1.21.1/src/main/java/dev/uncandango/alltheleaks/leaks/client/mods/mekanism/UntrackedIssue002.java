package dev.uncandango.alltheleaks.leaks.client.mods.mekanism;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "mekanism", versionRange = "[10.7.0.55,)", mixins = "main.LazyItemRendererMixin", description = "Clears `LazyItemRenderer#entityItem` on client level update")
public class UntrackedIssue002 {
}
