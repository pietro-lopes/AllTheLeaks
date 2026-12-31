package dev.uncandango.alltheleaks.leaks.common.mods.sanitydim;

import croissantnova.sanitydim.entity.InnerEntitySpawner;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.Map;

@Issue(modId = "sanitydim", versionRange = "*", description = "Removes the player from `InnerEntitySpawner#PLAYER_TO_SPAWN_TIMEOUT` on player clone and logout")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(InnerEntitySpawner.class, "PLAYER_TO_SPAWN_TIMEOUT", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removePlayerOnLogout);
    }

    private void removeOldPlayer(PlayerEvent.Clone event) {
        InnerEntitySpawner.PLAYER_TO_SPAWN_TIMEOUT.remove(event.getOriginal());
    }

    private void removePlayerOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        InnerEntitySpawner.PLAYER_TO_SPAWN_TIMEOUT.remove(event.getEntity());
    }
}
