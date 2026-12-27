package dev.uncandango.alltheleaks.leaks.common.mods.gtceu;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "gtceu", versionRange = "(,8.0.0)", mixins = { "main.SurfaceIndicatorGeneratorMixin",
        "accessor.BulkSectionAccessAccessor" }, description = "Stops the cached `OreIndicatorPlacer`s from holding the world gen region that created them")
public class UntrackedIssue002 {
}
