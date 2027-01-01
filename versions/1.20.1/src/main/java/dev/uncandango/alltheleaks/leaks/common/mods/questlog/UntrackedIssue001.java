package dev.uncandango.alltheleaks.leaks.common.mods.questlog;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "questlog", versionRange = "[2.2.0,3.5.0)", through = "questlog", description = "Removes the objectives of Questlog from `TriggersEventBus#listeners` when the server has stopped, like newer versions of the mod do")
public class UntrackedIssue001 {
    private static final String OBJECTIVES = "org.infernalstudios.questlog.core.quests.objectives.";

    private static final VarHandle EVENTS;
    private static final VarHandle LISTENERS;

    static {
        var eventBus = ReflectionHelper.getClass("com.evandev.triggers.event.TriggersEventBus");
        EVENTS = ReflectionHelper.getFieldFromClass(ReflectionHelper.getClass("com.evandev.triggers.Triggers"),
                "EVENTS",
                eventBus, true);
        LISTENERS = ReflectionHelper.getFieldFromClass(eventBus, "listeners", Map.class, false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::removeObjectives);
    }

    // The quests of the next world add their own again
    private void removeObjectives(ServerStoppedEvent event) {
        Map<Class<?>, List<?>> listeners = ReflectionHelper.cast(LISTENERS.get((Object) EVENTS.get()));
        listeners.values().forEach(list -> list.removeIf(listener -> listener.getClass().getName().startsWith(
                OBJECTIVES)));
    }
}
