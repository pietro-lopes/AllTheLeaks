package dev.uncandango.alltheleaks.leaks.client.mods.mowziesmobs;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "mowziesmobs", versionRange = "[1.8.2,)", mixins = { "main.MowzieEntityModelMixin",
        "main.accessor.ModelNagaAccessor",
        "main.RenderUmvuthiMixin",
        "main.accessor.MMModelAnimatorAccessor" }, description = "Clears the last rendered entity of `MowzieEntityModel`, `ModelNaga` and `RenderUmvuthi` on level update")
public class UntrackedIssue001 {
}
