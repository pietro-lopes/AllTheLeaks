package dev.uncandango.alltheleaks.leaks.client.mods.neiaddon;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import neiaddon.JeiAreas;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "neiaddon", versionRange = "[1.4.1,)", description = "Clears `JeiAreas#exclusionScreen` on clone and logout")
public class UntrackedIssue001 {
    public static final VarHandle EXCLUSION_SCREEN;

    static {
        EXCLUSION_SCREEN = ReflectionHelper.getFieldFromClass(JeiAreas.class, "exclusionScreen", Screen.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLogout);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        EXCLUSION_SCREEN.set((Screen) null);
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        EXCLUSION_SCREEN.set((Screen) null);
    }
}
