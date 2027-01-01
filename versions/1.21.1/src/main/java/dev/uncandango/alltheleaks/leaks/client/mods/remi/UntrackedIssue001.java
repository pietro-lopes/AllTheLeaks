package dev.uncandango.alltheleaks.leaks.client.mods.remi;

import com.evandev.remi.integration.emi.ScreenManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import java.lang.invoke.VarHandle;

@Issue(modId = "remi", versionRange = "[4.1.0,)", description = "Clears `ScreenManager#screen` when the player leaves or is replaced, the menu of the screen can hold the player")
public class UntrackedIssue001 {
    public static final VarHandle SCREEN;

    static {
        SCREEN = ReflectionHelper.getFieldFromClass(ScreenManager.class, "screen", Screen.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLogout);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        SCREEN.set((Screen) null);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        SCREEN.set((Screen) null);
    }
}
