package dev.uncandango.alltheleaks.leaks.common.mods.apoli;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import io.github.edwinmindcraft.apoli.common.power.ModifyPlayerSpawnPower;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "apoli", versionRange = "[1.20.1-2.9.0.8,)", description = "Removes the player from `ModifyPlayerSpawnPower#PLAYERS_TO_RESPAWN` after the respawn, it is only used while the respawn is handled")
public class UntrackedIssue001 {
    public static final VarHandle PLAYERS_TO_RESPAWN;

    static {
        PLAYERS_TO_RESPAWN = ReflectionHelper.getFieldFromClass(ModifyPlayerSpawnPower.class, "PLAYERS_TO_RESPAWN",
                Set.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(EventPriority.LOWEST, this::removeRespawned);
    }

    // The player before the respawn has the same id, so this removes that one too
    private void removeRespawned(PlayerEvent.PlayerRespawnEvent event) {
        ((Set<?>) PLAYERS_TO_RESPAWN.get()).remove(event.getEntity());
    }
}
