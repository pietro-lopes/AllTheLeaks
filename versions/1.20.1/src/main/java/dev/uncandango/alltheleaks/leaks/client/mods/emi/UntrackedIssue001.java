package dev.uncandango.alltheleaks.leaks.client.mods.emi;

import dev.emi.emi.runtime.EmiHistory;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodType;

@Issue(modId = "emi", versionRange = "[1.0.21,)", description = "Clears `EmiHistory` when client player cloned or logout",
        suspects = "dev.emi.emi.runtime.EmiHistory#HISTORIES")
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearPlayerFromHistory);
        gameBus.addListener(this::clearPlayerFromHistoryOnLogout);
    }

    static {
        try {
            EmiHistory.class.getDeclaredMethod("clear");
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(EmiHistory.class, "clear",
                MethodType.methodType(void.class), true);
    }

    private void clearPlayerFromHistory(ClientPlayerNetworkEvent.Clone event) {
        EmiHistory.clear();
    }

    private void clearPlayerFromHistoryOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        EmiHistory.clear();
    }
}
