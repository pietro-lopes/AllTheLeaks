package dev.uncandango.alltheleaks.leaks.common.mods.cobblemon;

import com.bedrockk.molang.runtime.MoLangEnvironment;
import com.bedrockk.molang.runtime.MoLangRuntime;
import com.bedrockk.molang.runtime.struct.QueryStruct;
import com.cobblemon.mod.common.util.MoLangExtensionsKt;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.util.HashMap;

@Issue(modId = "cobblemon", versionRange = "[1.8.4,)", description = "Removes the last entity from `MoLangExtensionsKt#mainThreadRuntime` when the server stops",
        suspects = "com.cobblemon.mod.common.util.MoLangExtensionsKt#mainThreadRuntime$delegate")
public class UntrackedIssue003 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(MoLangEnvironment.class, "query", QueryStruct.class, false);
        ReflectionHelper.getMethodFromClass(MoLangRuntime.class, "getEnvironment",
                MethodType.methodType(MoLangEnvironment.class), false);
        ReflectionHelper.getFieldFromClass(QueryStruct.class, "functions", HashMap.class, false);
        ReflectionHelper.getMethodFromClass(MoLangExtensionsKt.class, "getMainThreadRuntime",
                MethodType.methodType(MoLangRuntime.class), true);
    }

    public UntrackedIssue003() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeEntity);
    }

    // The tasks of Pokemon and NPCs set it again each time before they use the runtime
    private void removeEntity(ServerStoppedEvent event) {
        MoLangExtensionsKt.getMainThreadRuntime().getEnvironment().query.functions.remove("entity");
    }
}
