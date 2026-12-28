package dev.uncandango.alltheleaks.leaks.common.mods.supplementaries;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.mehvahdjukaar.supplementaries.common.worldgen.WaySignStructure;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;

@Issue(modId = "supplementaries", versionRange = "[1.21-3.0.0-alpha,1.21-3.2.0-beta)", description = "Clears the cache of `WaySignStructure` on server stopped")
public class UntrackedIssue003 {
    public UntrackedIssue003() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearRemaining);
    }

    static {
        var dummy = ReflectionHelper.getMethodFromClass(WaySignStructure.class, "clearCache",
                MethodType.methodType(void.class), true);
    }

    private void clearRemaining(ServerStoppedEvent event) {
        WaySignStructure.clearCache();
    }
}
