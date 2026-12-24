package dev.uncandango.alltheleaks.leaks.client.mods.nodeworks;

import damien.nodeworks.screen.InventoryTerminalScreen;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "nodeworks", versionRange = "[0.11.3,)", description = "Clears `InventoryTerminalScreen#activeScreen` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle ACTIVE_SCREEN;

    static {
        ACTIVE_SCREEN = ReflectionHelper.getFieldFromClass(InventoryTerminalScreen.class, "activeScreen",
                InventoryTerminalScreen.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearActiveScreen);
    }

    // It is set when the screen opens and never cleared
    private void clearActiveScreen(UpdateableLevel.RenderEnginesUpdated event) {
        ACTIVE_SCREEN.set((InventoryTerminalScreen) null);
    }
}
