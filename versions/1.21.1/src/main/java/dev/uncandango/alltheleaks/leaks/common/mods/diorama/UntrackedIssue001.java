package dev.uncandango.alltheleaks.leaks.common.mods.diorama;

import dev.diorama.share.OperatorWaypoints;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.UUID;

@Issue(modId = "diorama", versionRange = "[0.13.0,)", description = "Removes players from `OperatorWaypoints#listeners` when they log out")
public class UntrackedIssue001 {
    public static final VarHandle LISTENERS;

    static {
        LISTENERS = ReflectionHelper.getFieldFromClass(OperatorWaypoints.class, "listeners", Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOnLogout);
    }

    // The mod only does it when a waypoint changes
    @SuppressWarnings("unchecked")
    private void removeOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player))
            return;
        var waypoints = OperatorWaypoints.of(player.server);
        if (waypoints != null) {
            ((Map<UUID, Object>) LISTENERS.get(waypoints)).remove(player.getUUID(), player.connection);
        }
    }
}
