package dev.uncandango.alltheleaks.leaks.common.mods.chunky;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import org.popcraft.chunky.Chunky;
import org.popcraft.chunky.ChunkyForge;

@Issue(modId = "chunky", versionRange = "[1.3.92,)", mixins = "main.ChunkyForgeMixin", description = "Clears `ChunkyForge#chunky` when the server stops", suspects = {
        "org.popcraft.chunky.ChunkyForge#chunky", "org.popcraft.chunky.platform.ForgeServer#server",
        "org.popcraft.chunky.platform.ForgeWorld#world",
        "org.popcraft.chunky.platform.ForgeBorder#worldBorder" }, through = "org.popcraft.chunky.ChunkyForge")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ChunkyForge.class, "chunky", Chunky.class, false);
    }
}
