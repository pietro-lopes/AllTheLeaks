package dev.uncandango.alltheleaks.leaks.common.mods.forge;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "forge", versionRange = "*", description = "Replaces the streams of `Entity#isInFluidType()` and `RandomizableContainerBlockEntity#isEmpty()` with loops. Not a leak exactly but heavy allocation (by Arug)", mixins = {
        "main.EntityMixin2", "main.RandomizableContainerBlockEntityMixin" })
public class UntrackedIssue003 {
}
