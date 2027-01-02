package dev.uncandango.alltheleaks.leaks.client.mods.ponder;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "ponder", versionRange = "[1.0.39,)", mixins = "main.PonderLevelMixin", description = "Posts the unload event of `PonderLevel` on client level update, so that other mods let go of the scenes", suspects = {
        "dev.moddew.roboleg.ModuleNetwork#LOADED", "dev.moddew.roboleg.HoseNetwork#FLUIDS",
        "com.drmangotea.tfmg.content.electricity.base.ElectricNetworkManager#networks" }, through = "net.createmod.ponder.api.level.PonderLevel")
public class UntrackedIssue001 {
}
