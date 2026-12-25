package dev.uncandango.alltheleaks.leaks.common.mods.cobblemon;

import com.bedrockk.molang.runtime.MoParams;
import com.cobblemon.mod.common.CobblemonCallbacks;
import dev.uncandango.alltheleaks.annotation.Issue;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

@Issue(modId = "cobblemon", versionRange = "[1.8.4,)", mixins = "main.CobblemonCallbacksMixin", description = "Removes the values of the last events from `CobblemonCallbacks#runtime` when the server stops")
public class UntrackedIssue002 {
    // What each function was before an event replaced it, empty when there was none
    private static final Map<String, Optional<Function<MoParams, Object>>> ORIGINALS = new HashMap<>();

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::restoreFunctions);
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
            ORIGINALS.forEach((name, original) -> original.ifPresentOrElse(function -> functions.put(name, function),
                    () -> functions.remove(name)));
            ORIGINALS.clear();
        }
    }

    private static Map<String, Function<MoParams, Object>> functions() {
        return CobblemonCallbacks.INSTANCE.getRuntime().getEnvironment().query.functions;
    }
}
