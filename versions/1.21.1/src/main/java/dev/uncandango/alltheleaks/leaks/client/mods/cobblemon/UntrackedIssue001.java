package dev.uncandango.alltheleaks.leaks.client.mods.cobblemon;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "cobblemon", versionRange = "[1.8.4,)", mixins = "main.PosableEntityModelMixin", description = "Clears the last rendered entity from the `RenderContext` of `PosableEntityModel` on level update", suspects = {
        "com.cobblemon.mod.common.client.render.models.blockbench.PosableEntityModel#context",
        "com.cobblemon.mod.common.client.render.models.blockbench.PosableModel#context" })
public class UntrackedIssue001 {
}
