package dev.uncandango.alltheleaks.leaks.common.mods.corpse;

import de.maxhenkel.corpse.corelib.death.DeathEvents;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "corpse", versionRange = "[1.20.1-1.0.3,)", mixins = "main.DeathEventsMixin", description = "Removes the player from `DeathEvents#deathMap` on player clone and logout. The mod only does it when the drops of the player are not cancelled")
public class UntrackedIssue001 {
    public static final VarHandle DEATH_MAP;
    private static DeathEvents deathEvents;

    static {
        DEATH_MAP = ReflectionHelper.getFieldFromClass(DeathEvents.class, "deathMap", Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removePlayerOnLogout);
    }

    /** It is only known to the event bus */
    public static void onCreated(DeathEvents instance) {
        deathEvents = instance;
    }

    private void removeOldPlayer(PlayerEvent.Clone event) {
        remove(event.getOriginal());
    }

    private void removePlayerOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity());
    }

    private void remove(Player player) {
        if (deathEvents != null)
            ((Map<?, ?>) DEATH_MAP.get(deathEvents)).remove(player);
    }
}
