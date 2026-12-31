package dev.uncandango.alltheleaks.leaks.common.mods.radiantgear;

import com.illusivesoulworks.radiantgear.integration.dynamiclights.DynamicLightsModule;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "radiantgear", versionRange = "[2.1.0,)", extraModDep = "dynamiclights", extraModDepVersions = "*", mixins = "main.CuriosLightSourceMixin", description = "Removes the player from `DynamicLightsModule$CuriosLightSource#playerLightsMap` on player clone and logout. Dynamic Lights removes the light itself")
public class UntrackedIssue001 {
    public static final VarHandle PLAYER_LIGHTS_MAP;
    private static DynamicLightsModule.CuriosLightSource lightSource;

    static {
        PLAYER_LIGHTS_MAP = ReflectionHelper.getFieldFromClass(DynamicLightsModule.CuriosLightSource.class,
                "playerLightsMap", Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removePlayerOnLogout);
    }

    /** It is only known to the event bus */
    public static void onCreated(DynamicLightsModule.CuriosLightSource instance) {
        lightSource = instance;
    }

    private void removeOldPlayer(PlayerEvent.Clone event) {
        remove(event.getOriginal());
    }

    private void removePlayerOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity());
    }

    private void remove(Player player) {
        if (lightSource != null)
            ((Map<?, ?>) PLAYER_LIGHTS_MAP.get(lightSource)).remove(player);
    }
}
