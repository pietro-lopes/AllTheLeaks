package dev.uncandango.alltheleaks.leaks.client.mods.weaversparadise;

import dev.uncandango.alltheleaks.annotation.Issue;

// The range is closed because the whole mixin of Weaver's Paradise is replaced, a change in it would be lost
@Issue(modId = "weaversparadise", versionRange = "[1.6.4,1.7)", mixins = "main.WeaversParadiseLivingRendererMixin", mixinsToCancel = "xox.labvorty.weaversparadise.mixins.client.LivingRendererMixin", description = "Replaces the mixin that keeps the last entity in every living entity renderer")
public class UntrackedIssue001 {
}
