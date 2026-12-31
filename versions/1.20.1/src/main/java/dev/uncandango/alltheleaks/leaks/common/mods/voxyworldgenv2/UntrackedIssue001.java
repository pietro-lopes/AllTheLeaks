package dev.uncandango.alltheleaks.leaks.common.mods.voxyworldgenv2;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "voxyworldgenv2", versionRange = "[2.2.1-forge.1,)", description = "Replaces the old player in `PlayerTracker#players` on respawn, and removes it on logout")
public class UntrackedIssue001 {
    public static final VarHandle INSTANCE;
    public static final VarHandle PLAYERS;

    static {
        var tracker = ReflectionHelper.getClass("com.ethan.voxyworldgenv2.core.PlayerTracker");
        INSTANCE = ReflectionHelper.getFieldFromClass(tracker, "INSTANCE", tracker, true);
        PLAYERS = ReflectionHelper.getFieldFromClass(tracker, "players", Set.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::replaceOnRespawn);
        gameBus.addListener(this::removeOnLogout);
    }

    @SuppressWarnings("unchecked")
    private static Set<ServerPlayer> players() {
        return (Set<ServerPlayer>) PLAYERS.get(INSTANCE.get());
    }

    private static boolean removeOthers(Player player, boolean itself) {
        return players().removeIf(
                tracked -> tracked.getUUID().equals(player.getUUID()) && (itself || tracked != player));
    }

    private void replaceOnRespawn(PlayerEvent.PlayerRespawnEvent event) {
        // The mod only adds players that join
        if (event.getEntity() instanceof ServerPlayer player && removeOthers(player, false))
            players().add(player);
    }

    private void removeOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        removeOthers(event.getEntity(), true);
    }
}
