package dev.uncandango.alltheleaks.leaks.client.mods.botania;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "botania", versionRange = "[1.20.1-450,)", mixins = "main.CorporeaCrystalCubeBlockEntityRendererMixin", description = "Clears `CorporeaCrystalCubeBlockEntityRenderer#entity` when the client level changes")
public class UntrackedIssue002 {
}
