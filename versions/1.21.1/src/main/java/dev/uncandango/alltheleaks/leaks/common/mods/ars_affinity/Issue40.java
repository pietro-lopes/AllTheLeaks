package dev.uncandango.alltheleaks.leaks.common.mods.ars_affinity;

import com.github.ars_affinity.capability.PlayerAffinityData;
import com.github.ars_affinity.capability.PlayerAffinityDataProvider;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.UUID;

@Issue(issueId = "#40", modId = "ars_affinity", versionRange = "[1.0,)", description = "Updates the player at `PlayerAffinityDataProvider#playerDataCache` on clone and removes it on logout")
public class Issue40 {
    public static final VarHandle PLAYER_DATA_CACHE;

    public Issue40() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updatePlayerOnClone);
        // The mod saves the data on logout, and needs it in the cache for that
        gameBus.addListener(EventPriority.LOWEST, this::removePlayerOnLogout);
    }

    static {
        PLAYER_DATA_CACHE = ReflectionHelper.getFieldFromClass(PlayerAffinityDataProvider.class, "playerDataCache",
                Map.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(PlayerAffinityData.class, "setPlayer",
                MethodType.methodType(void.class, Player.class), false);
    }

    private void updatePlayerOnClone(PlayerEvent.Clone event) {
        ((Map<UUID, PlayerAffinityData>) PLAYER_DATA_CACHE.get()).computeIfPresent(event.getEntity().getUUID(),
                (uuid, playerAffinityData) -> {
                    playerAffinityData.setPlayer(event.getEntity());
                    return playerAffinityData;
                });
    }

    private void removePlayerOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ((Map<UUID, PlayerAffinityData>) PLAYER_DATA_CACHE.get()).remove(event.getEntity().getUUID());
    }
}
