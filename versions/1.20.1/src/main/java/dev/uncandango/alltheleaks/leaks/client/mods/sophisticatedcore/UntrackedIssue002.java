package dev.uncandango.alltheleaks.leaks.client.mods.sophisticatedcore;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.crafting.ICraftingUIPart;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "sophisticatedcore", versionRange = "[1.5.44.2519,1.5.49.2538)", description = "Clears the last screen of `StorageScreenBase#craftingUIPart` on clone and logout")
public class UntrackedIssue002 {
    public static final VarHandle CRAFTING_UI_PART;

    static {
        CRAFTING_UI_PART = ReflectionHelper.getFieldFromClass(StorageScreenBase.class, "craftingUIPart",
                ICraftingUIPart.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(ICraftingUIPart.class, "onCraftingSlotsHidden",
                MethodType.methodType(void.class), false);
        ReflectionHelper.getMethodFromClass(ICraftingUIPart.class, "setStorageScreen",
                MethodType.methodType(void.class, StorageScreenBase.class), false);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLogout);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearScreen();
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearScreen();
    }

    private static void clearScreen() {
        var part = (ICraftingUIPart) CRAFTING_UI_PART.get();
        // Without its buttons it does not use the screen any more, in case one is still open
        part.onCraftingSlotsHidden();
        part.setStorageScreen(null);
    }
}
