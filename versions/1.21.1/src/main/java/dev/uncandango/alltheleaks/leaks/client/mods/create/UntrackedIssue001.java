package dev.uncandango.alltheleaks.leaks.client.mods.create;

import dev.uncandango.alltheleaks.annotation.Issue;

// Same fix as Issue9858, but these are held through the level of a contraption, which is a class of Create itself
@Issue(modId = "create", versionRange = "[6.0.0,6.0.10]", mixins = "main.VirtualRenderWorldMixin", description = "Posts the unload event of `VirtualRenderWorld` on client level update, so Flywheel releases it", suspects = {
        "dev.engine_room.flywheel.impl.visualization.VisualizationManagerImpl#MANAGERS",
        "dev.engine_room.flywheel.lib.util.LevelAttached$CleaningAction#cache" }, through = "create")
public class UntrackedIssue001 {
}
