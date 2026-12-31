package dev.uncandango.alltheleaks.leaks.client.mods.ars_affinity;

import com.github.ars_affinity.capability.PlayerAffinityData;
import com.github.ars_affinity.capability.PlayerAffinityDataProvider;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.UUID;

@Issue(issueId = "#40", modId = "ars_affinity", versionRange = "[1.0,)", description = "Updates the client player at `PlayerAffinityDataProvider#playerDataCache` on clone and removes it when leaving")
public class Issue40 {
    public static final VarHandle PLAYER_DATA_CACHE;
    public static final VarHandle PLAYER;

    static {
        PLAYER_DATA_CACHE = ReflectionHelper.getFieldFromClass(PlayerAffinityDataProvider.class, "playerDataCache",
                Map.class, true);
        PLAYER = ReflectionHelper.getFieldFromClass(PlayerAffinityData.class, "player", Player.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(PlayerAffinityData.class, "setPlayer",
                MethodType.methodType(void.class, Player.class), false);
    }

    public Issue40() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updatePlayerOnClone);
        gameBus.addListener(this::removePlayerOnLeave);
    }

    // The server only sends the data at login, so it has to stay
    private void updatePlayerOnClone(ClientPlayerNetworkEvent.Clone event) {
        for (var data : cache().values()) {
            if (PLAYER.get(data) == event.getOldPlayer())
                data.setPlayer(event.getNewPlayer());
        }
    }

    // The keys are not always the id of the player, Ars Affinity Fix has its own for the client
    private void removePlayerOnLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        if (event.getPlayer() == null)
            return;
        if (Minecraft.getInstance().hasSingleplayerServer()) {
            // The server can share the entry and has not saved it yet, it clears the cache when it stops
            for (var data : cache().values()) {
                if (PLAYER.get(data) == event.getPlayer())
                    data.setPlayer(null);
            }
        } else {
            cache().values().removeIf(data -> PLAYER.get(data) == event.getPlayer());
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<UUID, PlayerAffinityData> cache() {
        return (Map<UUID, PlayerAffinityData>) PLAYER_DATA_CACHE.get();
    }
}
