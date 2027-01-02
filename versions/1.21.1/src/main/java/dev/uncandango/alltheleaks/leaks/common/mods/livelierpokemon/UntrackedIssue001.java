package dev.uncandango.alltheleaks.leaks.common.mods.livelierpokemon;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import necro.livelier.pokemon.common.weather.Weather;
import necro.livelier.pokemon.common.weather.WeatherManager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Issue(modId = "livelierpokemon", versionRange = "[2.1.0,)", description = "Removes old players from `Weather#players` on clone and logout, and clears `WeatherManager#WEATHER_MAP` on server stopped. The mod never ticks its weather, so it never ends")
public class UntrackedIssue001 {
    private static final VarHandle WEATHER_MAP;
    private static final VarHandle ACTIVE_SOURCES;
    private static final VarHandle PLAYERS;

    static {
        WEATHER_MAP = ReflectionHelper.getFieldFromClass(WeatherManager.class, "WEATHER_MAP", Map.class, true);
        ACTIVE_SOURCES = ReflectionHelper.getFieldFromClass(WeatherManager.class, "ACTIVE_SOURCES", Set.class, true);
        PLAYERS = ReflectionHelper.getFieldFromClass(Weather.class, "players", Set.class, false);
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
        ((Map<?, ?>) WEATHER_MAP.get()).clear();
        ((Set<?>) ACTIVE_SOURCES.get()).clear();
    }

    private static void removePlayer(Player player) {
        for (var weathers : ((Map<?, ?>) WEATHER_MAP.get()).values()) {
            for (var weather : (List<?>) weathers)
                ((Set<?>) PLAYERS.get((Weather) weather)).removeIf(key -> key == player);
        }
    }
}
