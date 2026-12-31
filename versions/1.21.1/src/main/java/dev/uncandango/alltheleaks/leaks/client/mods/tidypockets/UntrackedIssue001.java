package dev.uncandango.alltheleaks.leaks.client.mods.tidypockets;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import io.github.profetgit.tidypockets.anim.FlyAnims;
import io.github.profetgit.tidypockets.lock.ContainerLocks;
import io.github.profetgit.tidypockets.tools.ContainerTools;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.List;

@Issue(modId = "tidypockets", versionRange = "[1.4.4+1.21.1-neoforge,)", description = "Clears the last menu and screen in `FlyAnims`, `ContainerLocks` and `ContainerTools` when the client level or player changes")
public class UntrackedIssue001 {
    public static final VarHandle SNAP_MENU;
    public static final VarHandle FLIGHTS;
    public static final VarHandle OPEN_MENU;
    public static final VarHandle SEARCH;
    public static final VarHandle SEARCH_SCREEN;
    public static final VarHandle PLACED;
    public static final VarHandle PLACED_SCREEN;
    public static final VarHandle WAITING;
    public static final VarHandle MODDED;

    static {
        SNAP_MENU = ReflectionHelper.getFieldFromClass(FlyAnims.class, "snapMenu", AbstractContainerMenu.class, true);
        FLIGHTS = ReflectionHelper.getFieldFromClass(FlyAnims.class, "FLIGHTS", List.class, true);
        OPEN_MENU = ReflectionHelper.getFieldFromClass(ContainerLocks.class, "openMenu", AbstractContainerMenu.class,
                true);
        SEARCH = ReflectionHelper.getFieldFromClass(ContainerTools.class, "search", EditBox.class, true);
        SEARCH_SCREEN = ReflectionHelper.getFieldFromClass(ContainerTools.class, "searchScreen",
                AbstractContainerScreen.class,
                true);
        PLACED = ReflectionHelper.getFieldFromClass(ContainerTools.class, "placed", List.class, true);
        PLACED_SCREEN = ReflectionHelper.getFieldFromClass(ContainerTools.class, "placedScreen",
                AbstractContainerScreen.class,
                true);
        WAITING = ReflectionHelper.getFieldFromClass(ContainerTools.class, "waiting", AbstractContainerScreen.class,
                true);
        MODDED = ReflectionHelper.getFieldFromClass(ContainerTools.class, "modded", AbstractContainerScreen.class,
                true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clear();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clear();
    }

    // All of it is set again when the next container is opened
    private static void clear() {
        SNAP_MENU.set((AbstractContainerMenu) null);
        ((List<?>) FLIGHTS.get()).clear();
        OPEN_MENU.set((AbstractContainerMenu) null);
        SEARCH.set((EditBox) null);
        SEARCH_SCREEN.set((AbstractContainerScreen<?>) null);
        ((List<?>) PLACED.get()).clear();
        PLACED_SCREEN.set((AbstractContainerScreen<?>) null);
        WAITING.set((AbstractContainerScreen<?>) null);
        MODDED.set((AbstractContainerScreen<?>) null);
    }
}
