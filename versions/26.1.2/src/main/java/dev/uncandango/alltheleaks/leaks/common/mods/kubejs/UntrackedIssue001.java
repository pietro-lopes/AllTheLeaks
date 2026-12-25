package dev.uncandango.alltheleaks.leaks.common.mods.kubejs;

import com.google.common.collect.MapMaker;
import dev.latvian.mods.kubejs.KubeJS;
import dev.latvian.mods.kubejs.KubeJSCommon;
import dev.latvian.mods.rhino.ContextFactory;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.ContextFactoryAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Issue(modId = "kubejs", versionRange = "[26.1.2-8.0.9,)", mixins = { "main.KubeJSContextFactoryMixin",
        "main.accessor.ContextFactoryAccessor" }, description = "Removes the server script contexts from the main thread on server stopped")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        var dummy = KubeJS.PROXY;
        ReflectionHelper.getMethodFromClass(KubeJSCommon.class, "runInMainThread",
                MethodType.methodType(void.class, Runnable.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearContexts);
    }

    // Used by the mixin. It is a separate class so the mixin still works when a check above fails
    public static class ServerFactories {
        // Weak, so they are not kept when the listener is not registered
        private static final Set<ContextFactory> FACTORIES = Collections
                .newSetFromMap(new MapMaker().weakKeys().makeMap());

        public static void add(ContextFactory factory) {
            FACTORIES.add(factory);
        }
    }

    // A context keeps its factory, and with it the ThreadLocal that has the context, so it stays until its thread ends.
    // The first scripts of a world are loaded by the render thread, and /reload replaces their factory
    private void clearContexts(ServerStoppedEvent event) {
        var factories = List.copyOf(ServerFactories.FACTORIES);
        factories.forEach(ServerFactories.FACTORIES::remove);
        removeContexts(factories);
        KubeJS.PROXY.runInMainThread(() -> removeContexts(factories));
    }

    private static void removeContexts(List<ContextFactory> factories) {
        factories.forEach(factory -> {
            if ((Object) factory instanceof ContextFactoryAccessor accessor) {
                accessor.getCurrentContext().remove();
            }
        });
    }
}
