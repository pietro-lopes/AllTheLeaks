package dev.uncandango.alltheleaks.leaks.common.mods.projectred_expansion;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mrtjp.projectred.expansion.MovementManager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

@Issue(modId = "projectred_expansion", versionRange = "[4.22.0-alpha+11,)", description = "Removes old players from `MovementManager#watchingPlayers/newWatchers` on clone and logout, and clears both on server stopped")
public class UntrackedIssue001 {
    public static final VarHandle SERVER_INSTANCE;
    public static final VarHandle WATCHING_PLAYERS;
    public static final VarHandle NEW_WATCHERS;

    static {
        SERVER_INSTANCE = ReflectionHelper.getFieldFromClass(MovementManager.class, "SERVER_INSTANCE",
                IdentityHashMap.class, true);
        WATCHING_PLAYERS = ReflectionHelper.getFieldFromClass(MovementManager.class, "watchingPlayers", HashMap.class,
                false);
        NEW_WATCHERS = ReflectionHelper.getFieldFromClass(MovementManager.class, "newWatchers", HashMap.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOnClone);
        gameBus.addListener(this::removeOnLogout);
        gameBus.addListener(this::clearOnServerStopped);
    }

    private void removeOnClone(PlayerEvent.Clone event) {
        removePlayer(event.getOriginal());
    }

    private void removeOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        removePlayer(event.getEntity());
    }

    private void clearOnServerStopped(ServerStoppedEvent event) {
        for (var manager : managers().values()) {
            ((Map<?, ?>) WATCHING_PLAYERS.get(manager)).clear();
            ((Map<?, ?>) NEW_WATCHERS.get(manager)).clear();
        }
    }

    // The clone has the entity id of the original after a respawn and players are equal by id, so compare the instances
    private static void removePlayer(Player player) {
        for (var manager : managers().values()) {
            ((Map<?, ?>) WATCHING_PLAYERS.get(manager)).keySet().removeIf(key -> key == player);
            ((Map<?, ?>) NEW_WATCHERS.get(manager)).keySet().removeIf(key -> key == player);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<?, MovementManager> managers() {
        return (Map<?, MovementManager>) (Map<?, ?>) (IdentityHashMap<?, ?>) SERVER_INSTANCE.get();
    }
}
