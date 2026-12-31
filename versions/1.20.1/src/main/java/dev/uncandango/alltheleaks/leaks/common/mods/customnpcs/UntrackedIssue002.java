package dev.uncandango.alltheleaks.leaks.common.mods.customnpcs;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;

@Issue(modId = "customnpcs", versionRange = "[1.20.1.20260711,)", mixins = "main.NpcWalkNodeEvaluatorMixin", suspects = {
        "net.minecraft.world.entity.Mob#navigation",
        "net.minecraft.world.level.pathfinder.NodeEvaluator#level",
        "net.minecraft.world.level.PathNavigationRegion#chunks" }, through = "noppes.npcs.ai.NpcWalkNodeEvaluator", description = "Keeps the region of the last path in a weak reference. `NpcWalkNodeEvaluator#done` holds it, with chunks that were unloaded since")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        ReflectionHelper.getClass("noppes.npcs.ai.NpcWalkNodeEvaluator");
    }
}
