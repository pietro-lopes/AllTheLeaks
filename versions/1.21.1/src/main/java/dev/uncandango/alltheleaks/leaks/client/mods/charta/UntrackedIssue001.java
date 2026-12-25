package dev.uncandango.alltheleaks.leaks.client.mods.charta;

import dev.uncandango.alltheleaks.annotation.Issue;

// The range is closed because the whole mixin of Charta is replaced, a change in it would be lost
@Issue(modId = "charta", versionRange = "[1.2.5,1.3)", mixins = "main.ChartaEntityRendererMixin", mixinsToCancel = "dev.lucaargolo.charta.mixin.EntityRendererMixin", description = "Replaces the mixin that keeps the last leashed entity in every entity renderer")
public class UntrackedIssue001 {
}
