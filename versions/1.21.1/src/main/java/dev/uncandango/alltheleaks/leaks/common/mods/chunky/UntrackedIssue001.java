package dev.uncandango.alltheleaks.leaks.common.mods.chunky;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import org.popcraft.chunky.Chunky;
import org.popcraft.chunky.ChunkyNeoForge;

@Issue(modId = "chunky", versionRange = "[1.4.16,)", mixins = "main.ChunkyNeoForgeMixin", description = "Clears `ChunkyNeoForge#chunky` when the server stops", suspects = {
        "org.popcraft.chunky.ChunkyNeoForge#chunky", "org.popcraft.chunky.platform.NeoForgeServer#server",
        "org.popcraft.chunky.platform.NeoForgeWorld#world",
        "org.popcraft.chunky.platform.NeoForgeBorder#worldBorder" }, through = "org.popcraft.chunky.ChunkyNeoForge")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ChunkyNeoForge.class, "chunky", Chunky.class, false);
    }
}
