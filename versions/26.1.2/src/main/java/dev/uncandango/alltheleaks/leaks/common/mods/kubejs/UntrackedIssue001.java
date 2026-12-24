package dev.uncandango.alltheleaks.leaks.common.mods.kubejs;

import dev.latvian.mods.kubejs.KubeJS;
import dev.latvian.mods.rhino.ContextFactory;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.ContextFactoryAccessor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.ArrayList;
import java.util.List;

@Issue(modId = "kubejs", versionRange = "[26.1.2-8.0.9,)", mixins = { "main.KubeJSContextFactoryMixin",
        "main.accessor.ContextFactoryAccessor" }, description = "Removes the server script contexts from the main thread on server stopped")
public class UntrackedIssue001 {
    private static final List<ContextFactory> SERVER_FACTORIES = new ArrayList<>();

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearContexts);
    }

    public static void addServerFactory(ContextFactory factory) {
        synchronized (SERVER_FACTORIES) {
            SERVER_FACTORIES.add(factory);
        }
    }

    // A context keeps its factory, and with it the ThreadLocal that has the context, so it stays until its thread ends.
    // The first scripts of a world are loaded by the render thread, and /reload replaces their factory
    private void clearContexts(ServerStoppedEvent event) {
        List<ContextFactory> factories;
        synchronized (SERVER_FACTORIES) {
            factories = List.copyOf(SERVER_FACTORIES);
            SERVER_FACTORIES.clear();
        }
        removeContexts(factories);
        KubeJS.PROXY.runInMainThread(() -> removeContexts(factories));
    }

    private static void removeContexts(List<ContextFactory> factories) {
        factories.forEach(factory -> ((ContextFactoryAccessor) factory).getCurrentContext().remove());
    }
}
