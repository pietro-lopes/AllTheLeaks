package dev.uncandango.alltheleaks.leaks.common.mods.biolith;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "biolith", versionRange = "[3.0.10,)", mixins = "main.DimensionBiomePlacementMixin", description = "Makes `DimensionBiomePlacement#EVALUATING_WORLD` hold the level weakly, it is never removed from the worker threads")
public class UntrackedIssue001 {
}
