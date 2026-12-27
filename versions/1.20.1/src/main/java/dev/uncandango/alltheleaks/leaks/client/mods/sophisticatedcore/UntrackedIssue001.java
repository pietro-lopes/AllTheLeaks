package dev.uncandango.alltheleaks.leaks.client.mods.sophisticatedcore;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.p3pp3rf1y.sophisticatedcore.client.LinkerCraftingDiagnostics;

import java.lang.invoke.VarHandle;

@Issue(modId = "sophisticatedcore", versionRange = "[1.5.44.2519,1.5.49.2538)", description = "Clears `LinkerCraftingDiagnostics#lastRequestedMenu` on clone and logout")
public class UntrackedIssue001 {
    public static final VarHandle LAST_REQUESTED_MENU;

    static {
        LAST_REQUESTED_MENU = ReflectionHelper.getFieldFromClass(LinkerCraftingDiagnostics.class, "lastRequestedMenu",
                AbstractContainerMenu.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLogout);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        LAST_REQUESTED_MENU.set((AbstractContainerMenu) null);
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        LAST_REQUESTED_MENU.set((AbstractContainerMenu) null);
    }
}
