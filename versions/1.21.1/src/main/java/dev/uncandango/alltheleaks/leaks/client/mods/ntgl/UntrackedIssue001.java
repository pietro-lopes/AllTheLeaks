package dev.uncandango.alltheleaks.leaks.client.mods.ntgl;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "ntgl", versionRange = "[3.1.0,)", suspects = {
        "com.nukateam.ntgl.common.handlers.PlayerEventHandler#lastSelectedSlots" }, description = "Clears `PlayerEventHandler#lastSelectedSlots` on client level update and player clone")
public class UntrackedIssue001 {
    private static final VarHandle LAST_SELECTED_SLOTS;

    static {
        LAST_SELECTED_SLOTS = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.nukateam.ntgl.common.handlers.PlayerEventHandler"), "lastSelectedSlots",
                Map.class, true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearOnLevelUpdate);
        NeoForge.EVENT_BUS.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clearSlots();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearSlots();
    }

    // The mod adds the players that are still there in their next tick
    private static void clearSlots() {
        ((Map<?, ?>) LAST_SELECTED_SLOTS.get()).clear();
    }
}
