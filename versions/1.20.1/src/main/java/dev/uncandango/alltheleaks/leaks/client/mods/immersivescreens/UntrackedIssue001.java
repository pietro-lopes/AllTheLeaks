package dev.uncandango.alltheleaks.leaks.client.mods.immersivescreens;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import dev.vitral.immersivescreens.ScreenFx;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "immersivescreens", versionRange = "[0.5.4,)", description = "Clears `ScreenFx#STATES`, `ScreenFx#current`, `ScreenFx#lastState` and `ScreenFx#lastPanel` when the client level or player changes")
public class UntrackedIssue001 {
    public static final VarHandle STATES;
    public static final VarHandle CURRENT;
    public static final VarHandle LAST_STATE;
    public static final VarHandle LAST_PANEL;

    static {
        var state = ReflectionHelper.getClass("dev.vitral.immersivescreens.ScreenFx$State");
        STATES = ReflectionHelper.getFieldFromClass(ScreenFx.class, "STATES", Map.class, true);
        CURRENT = ReflectionHelper.getFieldFromClass(ScreenFx.class, "current", state, true);
        LAST_STATE = ReflectionHelper.getFieldFromClass(ScreenFx.class, "lastState", state, true);
        LAST_PANEL = ReflectionHelper.getFieldFromClass(ScreenFx.class, "lastPanel", Screen.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clearScreens();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearScreens();
    }

    // The keys are weak, but each value has its screen too
    private void clearScreens() {
        ((Map<?, ?>) STATES.get()).clear();
        CURRENT.set(null);
        LAST_STATE.set(null);
        LAST_PANEL.set(null);
    }
}
