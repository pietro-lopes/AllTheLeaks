package dev.uncandango.alltheleaks.leaks.common.mods.dynamiclights;

import atomicstryker.dynamiclights.server.DynamicLights;
import atomicstryker.dynamiclights.server.modules.PlayerSelfLightSource;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.HashMap;

@Issue(modId = "dynamiclights", versionRange = "[1.20.1.0,)", description = "Removes the player from `PlayerSelfLightSource#playerLightsMap` on player clone and logout. The mod removes the light itself")
public class UntrackedIssue001 {
    public static final VarHandle INSTANCE;
    public static final VarHandle PLAYER_SELF_LIGHT_SOURCE;
    public static final VarHandle PLAYER_LIGHTS_MAP;

    static {
        INSTANCE = ReflectionHelper.getFieldFromClass(DynamicLights.class, "instance", DynamicLights.class, true);
        PLAYER_SELF_LIGHT_SOURCE = ReflectionHelper.getFieldFromClass(DynamicLights.class, "playerSelfLightSource",
                PlayerSelfLightSource.class, false);
        PLAYER_LIGHTS_MAP = ReflectionHelper.getFieldFromClass(PlayerSelfLightSource.class, "playerLightsMap",
                HashMap.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removePlayerOnLogout);
    }

    private void removeOldPlayer(PlayerEvent.Clone event) {
        remove(event.getOriginal());
    }

    private void removePlayerOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity());
    }

    private void remove(Player player) {
        var mod = (DynamicLights) INSTANCE.get();
        if (mod == null)
            return;
        var source = (PlayerSelfLightSource) PLAYER_SELF_LIGHT_SOURCE.get(mod);
        if (source != null)
            ((HashMap<?, ?>) PLAYER_LIGHTS_MAP.get(source)).remove(player);
    }
}
