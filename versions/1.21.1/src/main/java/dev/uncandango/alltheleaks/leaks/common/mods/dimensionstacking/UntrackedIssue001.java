package dev.uncandango.alltheleaks.leaks.common.mods.dimensionstacking;

import dev.fallingcloud.dimensionstacking.stack.BandTracker;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "dimensionstacking", versionRange = "[1.2.1,)", description = "Removes players that left from `BandTracker#STATES`, and clears it when the server stops")
public class UntrackedIssue001 {
    public static final VarHandle STATES;

    static {
        STATES = ReflectionHelper.getFieldFromClass(BandTracker.class, "STATES", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removePlayer);
        gameBus.addListener(this::clear);
    }

    // The mod synchronizes on the map too
    private void removePlayer(PlayerEvent.PlayerLoggedOutEvent event) {
        var states = (Map<?, ?>) STATES.get();
        synchronized (states) {
            states.remove(event.getEntity());
        }
    }

    private void clear(ServerStoppedEvent event) {
        var states = (Map<?, ?>) STATES.get();
        synchronized (states) {
            states.clear();
        }
    }
}
