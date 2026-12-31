package dev.uncandango.alltheleaks.leaks.common.mods.kubejs;

import dev.latvian.mods.kubejs.bindings.event.ServerEvents;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.ServerScriptManagerExtension;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.util.Map;

@Issue(modId = "kubejs", versionRange = "[2101.7.0-build.171,2101.7.1-build.181]", mixins = {
        "main.ServerScriptManagerMixin",
        "main.accessor.ContextFactoryAccessor" }, description = "Clears the contexts and event handlers of the server scripts on server stopped, and the contexts of the old `ServerScriptManager` on reload")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ServerEvents.class, "GROUP", EventGroup.class, true);
        ReflectionHelper.getMethodFromClass(EventGroup.class, "getHandlers",
                MethodType.methodType(Map.class), false);
        ReflectionHelper.getMethodFromClass(EventHandler.class, "clear",
                MethodType.methodType(void.class, ScriptType.class), false);
        ReflectionHelper.getFieldFromClass(ScriptType.class, "SERVER", ScriptType.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearContext);
    }

    private void clearContext(ServerStoppedEvent event) {
        var manager = event.getServer().getServerResources().managers().kjs$getServerScriptManager();
        if (manager != null) {
            if (manager instanceof ServerScriptManagerExtension extension) {
                extension.clearContext();
            }
        }
        ServerEvents.GROUP.getHandlers().values().forEach(handler -> handler.clear(ScriptType.SERVER));
    }
}
