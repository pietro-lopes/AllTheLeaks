package dev.uncandango.alltheleaks.leaks.client.mods.sophisticatedinventoryinteractions;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.p3pp3rf1y.sophisticatedinventoryinteractions.client.ClientEventHandler;
import net.p3pp3rf1y.sophisticatedinventoryinteractions.client.ScreenInteractionInjector;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "sophisticatedinventoryinteractions", versionRange = "[0.1.21,)", description = "Clears `ScreenInteractionInjector#screenContexts` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle SCREEN_INTERACTION_INJECTOR;
    public static final VarHandle SCREEN_CONTEXTS;

    static {
        SCREEN_INTERACTION_INJECTOR = ReflectionHelper.getFieldFromClass(ClientEventHandler.class,
                "SCREEN_INTERACTION_INJECTOR", ScreenInteractionInjector.class, true);
        SCREEN_CONTEXTS = ReflectionHelper.getFieldFromClass(ScreenInteractionInjector.class, "screenContexts",
                Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearScreenContexts);
    }

    // The map is weak, but its values keep their own key alive. The survival inventory replaces itself with the
    // creative
    // one while it is initialized, so its closing event comes before it is added and it is never removed
    private void clearScreenContexts(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) SCREEN_CONTEXTS.get((ScreenInteractionInjector) SCREEN_INTERACTION_INJECTOR.get())).clear();
    }
}
