package dev.uncandango.alltheleaks.leaks.client.mods.antos;

import com.craisinlord.antos.content.client.screen.ComputerScreen;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "antos", versionRange = "[1.4.6,)", description = "Lets the displays of the computers in `ComputerScreen#SESSIONS` update their level when the client level changes, the mod only does that while the screen is open. The previews of the archive too", suspects = {
        "com.craisinlord.antos.content.client.screen.ComputerScreen#archivePreviewLevel",
        "com.craisinlord.antos.content.client.screen.ComputerScreen#SESSIONS" })
public class UntrackedIssue001 {
    public static final VarHandle SESSIONS;
    public static final VarHandle APP;
    public static final VarHandle SCREEN;
    public static final VarHandle DISPLAYS;
    public static final MethodHandle BEGIN_FRAME;
    public static final MethodHandle CLEAR_ARCHIVE_PREVIEWS;

    static {
        SESSIONS = ReflectionHelper.getFieldFromClass(ComputerScreen.class, "SESSIONS", Map.class, true);
        // All apps of a session have the same screen
        APP = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getPrivateClass(ComputerScreen.class,
                        "com.craisinlord.antos.content.client.screen.ComputerScreen$Session"),
                "antazon", ReflectionHelper.getClass("com.craisinlord.antos.content.client.screen.AntazonApp"), false);
        SCREEN = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.craisinlord.antos.content.client.screen.ComputerApp"), "screen",
                ComputerScreen.class, false);
        DISPLAYS = ReflectionHelper.getFieldFromClass(ComputerScreen.class, "displays",
                ReflectionHelper.getClass("com.craisinlord.antos.content.client.screen.CustomDisplayViewer"), false);
        BEGIN_FRAME = ReflectionHelper.getMethodFromClass(
                ReflectionHelper.getClass("com.craisinlord.antos.content.client.screen.CustomDisplayViewer"),
                "beginFrame", MethodType.methodType(void.class), false);
        CLEAR_ARCHIVE_PREVIEWS = ReflectionHelper.getMethodFromClass(ComputerScreen.class, "clearArchivePreviews",
                MethodType.methodType(void.class), true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::updateDisplays);
    }

    // The sessions stay, they have the open windows
    private void updateDisplays(UpdateableLevel.RenderEnginesUpdated event) {
        try {
            CLEAR_ARCHIVE_PREVIEWS.invoke();
            for (Object session : ((Map<?, ?>) SESSIONS.get()).values()) {
                Object screen = SCREEN.get(APP.get(session));
                if (screen != null) {
                    Object displays = DISPLAYS.get(screen);
                    BEGIN_FRAME.invoke(displays);
                }
            }
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Failed to update the displays of AntOS", e);
        }
    }
}
