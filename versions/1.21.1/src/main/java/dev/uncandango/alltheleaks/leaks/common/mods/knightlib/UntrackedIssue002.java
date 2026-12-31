package dev.uncandango.alltheleaks.leaks.common.mods.knightlib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import dev.xylonity.knightlib.api.scheduler.TickScheduler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.util.List;

@Issue(modId = "knightlib", versionRange = "[2.2.0,)", description = "Clears `TickScheduler#LEVELS_TO_CLEAN` when the server has stopped")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(TickScheduler.class, "LEVELS_TO_CLEAN", List.class, true);
        ReflectionHelper.getMethodFromClass(TickScheduler.class, "clean", MethodType.methodType(void.class), true);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevels);
    }

    // The mod does this on the next server tick, which never comes for the levels that unload while the server stops
    private void clearLevels(ServerStoppedEvent event) {
        TickScheduler.clean();
    }
}
