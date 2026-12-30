package dev.uncandango.alltheleaks.leaks.client.mods.neiaddon;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import neiaddon.JeiBookmarks;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "neiaddon", versionRange = "[1.4.1,)", description = "Clears `JeiBookmarks#seenRuntime` and what was found in it when the client leaves the world")
public class UntrackedIssue002 {
    public static final VarHandle SEEN_RUNTIME;
    public static final VarHandle LIST;
    public static final VarHandle SKIPPED;

    static {
        SEEN_RUNTIME = ReflectionHelper.getFieldFromClass(JeiBookmarks.class, "seenRuntime", Object.class, true);
        LIST = ReflectionHelper.getFieldFromClass(JeiBookmarks.class, "list", Object.class, true);
        SKIPPED = ReflectionHelper.getFieldFromClass(JeiBookmarks.class, "skipped", Set.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearRuntime);
    }

    // The mod looks for the bookmarks again as soon as there is a world
    private void clearRuntime(UpdateableLevel.RenderEnginesUpdated event) {
        if (event.getLevel() == null) {
            SEEN_RUNTIME.set((Object) null);
            LIST.set((Object) null);
            ((Set<?>) SKIPPED.get()).clear();
        }
    }
}
