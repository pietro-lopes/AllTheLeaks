package dev.uncandango.alltheleaks.leaks.common.mods.cobblemon;

import com.bedrockk.molang.runtime.MoLangEnvironment;
import com.bedrockk.molang.runtime.MoLangRuntime;
import com.bedrockk.molang.runtime.MoParams;
import com.bedrockk.molang.runtime.struct.QueryStruct;
import com.cobblemon.mod.common.CobblemonCallbacks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

@Issue(modId = "cobblemon", versionRange = "[1.8.4,)", mixins = "main.CobblemonCallbacksMixin", description = "Removes the values of the last events from `CobblemonCallbacks#runtime` when the server stops",
        suspects = "com.cobblemon.mod.common.CobblemonCallbacks#runtime$delegate")
public class UntrackedIssue002 {
    // What each function was before an event replaced it, empty when there was none
    private static final Map<String, Optional<Function<MoParams, Object>>> ORIGINALS = new HashMap<>();

    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(MoLangEnvironment.class, "query", QueryStruct.class, false);
        ReflectionHelper.getMethodFromClass(MoLangRuntime.class, "getEnvironment",
                MethodType.methodType(MoLangEnvironment.class), false);
        ReflectionHelper.getFieldFromClass(QueryStruct.class, "functions", HashMap.class, false);
        ReflectionHelper.getFieldFromClass(CobblemonCallbacks.class, "INSTANCE", CobblemonCallbacks.class, true);
        ReflectionHelper.getMethodFromClass(CobblemonCallbacks.class, "getRuntime",
                MethodType.methodType(MoLangRuntime.class), false);
    }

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
