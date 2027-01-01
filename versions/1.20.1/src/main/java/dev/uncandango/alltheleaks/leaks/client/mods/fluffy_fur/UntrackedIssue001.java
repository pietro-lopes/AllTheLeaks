package dev.uncandango.alltheleaks.leaks.client.mods.fluffy_fur;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.ArrayList;

@Issue(modId = "fluffy_fur", versionRange = "[1.20.1-0.2,)", suspects = {
        "mod.maxbogomol.fluffy_fur.client.event.FluffyFurClientEvents#subCreativeTabButtons" }, description = "Clears `FluffyFurClientEvents#subCreativeTabButtons` on client player clone and logout")
public class UntrackedIssue001 {
    private static final VarHandle SUB_CREATIVE_TAB_BUTTONS;

    static {
        SUB_CREATIVE_TAB_BUTTONS = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("mod.maxbogomol.fluffy_fur.client.event.FluffyFurClientEvents"),
                "subCreativeTabButtons", ArrayList.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnClone);
        MinecraftForge.EVENT_BUS.addListener(this::clearOnLogout);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearButtons();
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearButtons();
    }

    // The mod fills it again when the creative inventory is opened
    private static void clearButtons() {
        ((ArrayList<?>) SUB_CREATIVE_TAB_BUTTONS.get()).clear();
    }
}
