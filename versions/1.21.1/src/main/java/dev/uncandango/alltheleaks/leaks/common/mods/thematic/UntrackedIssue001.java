package dev.uncandango.alltheleaks.leaks.common.mods.thematic;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "thematic", versionRange = "[1.7.1,)", description = "Clears `NeoForgeEventBridge#RESPAWNING` after a respawn. The mod adds the new player before it has its final id, so it can not find it again to remove it")
public class UntrackedIssue001 {
    public static final VarHandle RESPAWNING;

    static {
        RESPAWNING = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("bond.thematic.neoforge.NeoForgeEventBridge"), "RESPAWNING", Map.class, true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::clearAfterRespawn);
    }

    // The respawn comes right after the clone, nothing in it is needed anymore
    private void clearAfterRespawn(PlayerEvent.PlayerRespawnEvent event) {
        var respawning = (Map<?, ?>) RESPAWNING.get();
        synchronized (respawning) {
            respawning.clear();
        }
    }
}
