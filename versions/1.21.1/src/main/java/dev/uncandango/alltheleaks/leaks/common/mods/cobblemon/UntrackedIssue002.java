package dev.uncandango.alltheleaks.leaks.common.mods.cobblemon;

import com.bedrockk.molang.runtime.MoLangEnvironment;
import com.bedrockk.molang.runtime.MoLangRuntime;
import com.bedrockk.molang.runtime.MoParams;
import com.bedrockk.molang.runtime.struct.QueryStruct;
import com.cobblemon.mod.common.CobblemonCallbacks;
import com.cobblemon.mod.common.api.molang.ObjectValue;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

@Issue(modId = "cobblemon", versionRange = "[1.8.4,)", mixins = "main.CobblemonCallbacksMixin", description = "Removes the values of the last events from `CobblemonCallbacks#runtime` when the server stops, and the ones with an old player after a respawn and when a player leaves", suspects = "com.cobblemon.mod.common.CobblemonCallbacks#runtime$delegate")
public class UntrackedIssue002 {
    // What each function was before an event replaced it, empty when there was none
    private static final Map<String, Optional<Function<MoParams, Object>>> ORIGINALS = new HashMap<>();
    // The functions that return a player now
    private static final Map<String, WeakReference<Player>> PLAYERS = new HashMap<>();

    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(MoLangEnvironment.class, "query", QueryStruct.class, false);
        ReflectionHelper.getMethodFromClass(MoLangRuntime.class, "getEnvironment",
                MethodType.methodType(MoLangEnvironment.class), false);
        ReflectionHelper.getFieldFromClass(QueryStruct.class, "functions", HashMap.class, false);
        ReflectionHelper.getFieldFromClass(CobblemonCallbacks.class, "INSTANCE", CobblemonCallbacks.class, true);
        ReflectionHelper.getMethodFromClass(CobblemonCallbacks.class, "getRuntime",
                MethodType.methodType(MoLangRuntime.class), false);
        ReflectionHelper.getMethodFromClass(ObjectValue.class, "getObj", MethodType.methodType(Object.class), false);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::restoreFunctions);
        // The mod runs its own events of these first
        gameBus.addListener(EventPriority.LOWEST, this::removeOnRespawn);
        gameBus.addListener(EventPriority.LOWEST, this::removeOnLogout);
    }

    public static void rememberPlayers(Map<String, ?> values) {
        synchronized (ORIGINALS) {
            values.forEach((name, value) -> {
                if (value instanceof ObjectValue<?> object && object.getObj() instanceof Player player)
                    PLAYERS.put(name, new WeakReference<>(player));
                else
                    PLAYERS.remove(name);
            });
        }
    }

    private void removeOnRespawn(PlayerEvent.PlayerRespawnEvent event) {
        var newPlayer = event.getEntity();
        restorePlayers(player -> player != newPlayer && player.getUUID().equals(newPlayer.getUUID()));
    }

    private void removeOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        restorePlayers(player -> player == event.getEntity());
    }

    // Only the values with that player, a script can still use the others later
    private static void restorePlayers(Predicate<Player> isOld) {
        synchronized (ORIGINALS) {
            if (PLAYERS.isEmpty())
                return;
            var functions = functions();
            PLAYERS.entrySet().removeIf(entry -> {
                var player = entry.getValue().get();
                if (player != null && !isOld.test(player))
                    return false;
                var original = ORIGINALS.get(entry.getKey());
                if (player != null && original != null)
                    restore(functions, entry.getKey(), original);
                return true;
            });
        }
    }

    private static void restore(Map<String, Function<MoParams, Object>> functions, String name,
            Optional<Function<MoParams, Object>> original) {
        original.ifPresentOrElse(function -> functions.put(name, function), () -> functions.remove(name));
    }

    public static void rememberFunctions(Set<String> names) {
        var functions = functions();
        synchronized (ORIGINALS) {
            for (var name : names) {
                if (!ORIGINALS.containsKey(name))
                    ORIGINALS.put(name, Optional.ofNullable(functions.get(name)));
            }
        }
    }

    // Not after each event, a script can still use the values later
    private void restoreFunctions(ServerStoppedEvent event) {
        synchronized (ORIGINALS) {
            if (ORIGINALS.isEmpty())
                return;
            var functions = functions();
            ORIGINALS.forEach((name, original) -> restore(functions, name, original));
            ORIGINALS.clear();
            PLAYERS.clear();
        }
    }

    private static Map<String, Function<MoParams, Object>> functions() {
        return CobblemonCallbacks.INSTANCE.getRuntime().getEnvironment().query.functions;
    }
}
