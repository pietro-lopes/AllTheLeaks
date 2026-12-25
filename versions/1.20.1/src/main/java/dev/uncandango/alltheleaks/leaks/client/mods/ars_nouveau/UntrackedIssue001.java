package dev.uncandango.alltheleaks.leaks.client.mods.ars_nouveau;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "ars_nouveau", versionRange = "[4.0.0,)", mixins = { "main.GenericFamiliarRendererMixin",
        "main.AmethystGolemRendererMixin" }, description = "Clears the last rendered entity of `GenericFamiliarRenderer` and `AmethystGolemRenderer` on level update")
public class UntrackedIssue001 {
}
