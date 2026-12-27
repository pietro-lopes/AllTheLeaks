package dev.uncandango.alltheleaks.leaks.client.mods.clientsort;

import dev.terminalmc.clientsort.client.gui.TriggerButtonManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Collection;

@Issue(modId = "clientsort", versionRange = "*", description = "Clears `TriggerButtonManager#screen` and its buttons on clone and logout")
public class UntrackedIssue001 {
    public static final VarHandle SCREEN;
    public static final VarHandle CONTAINER_BUTTONS;
    public static final VarHandle VISIBLE_CONTAINER_BUTTONS;
    public static final VarHandle PLAYER_BUTTONS;
    public static final VarHandle VISIBLE_PLAYER_BUTTONS;

    static {
        SCREEN = ReflectionHelper.getFieldFromClass(TriggerButtonManager.class, "screen", AbstractContainerScreen.class,
                true);
        CONTAINER_BUTTONS = getButtons("containerButtons");
        VISIBLE_CONTAINER_BUTTONS = getButtons("visibleContainerButtons");
        PLAYER_BUTTONS = getButtons("playerButtons");
        VISIBLE_PLAYER_BUTTONS = getButtons("visiblePlayerButtons");
    }

    // LinkedHashSet until 2.2.0, LinkedList since 2.2.1
    private static VarHandle getButtons(String fieldName) {
        try {
            var type = TriggerButtonManager.class.getDeclaredField(fieldName).getType();
            return ReflectionHelper.getFieldFromClass(TriggerButtonManager.class, fieldName, type, true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLoggout);
    }

    private void clearOnLoggout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearAll();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearAll();
    }

    private void clearAll() {
        SCREEN.set((Object) null);
        ((Collection<?>) CONTAINER_BUTTONS.get()).clear();
        ((Collection<?>) VISIBLE_CONTAINER_BUTTONS.get()).clear();
        ((Collection<?>) PLAYER_BUTTONS.get()).clear();
        ((Collection<?>) VISIBLE_PLAYER_BUTTONS.get()).clear();
    }
}
