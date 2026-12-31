package dev.uncandango.alltheleaks.leaks.client.mods.irons_spellbooks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.gui.overlays.SpellWheelOverlay;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "irons_spellbooks", versionRange = "[1.20.1-3.4.0,)", description = "Clears `SpellWheelOverlay#swsm` on client clone and logout")
public class UntrackedIssue004 {
    public static final VarHandle SELECTION_MANAGER;
    public static final VarHandle WHEEL_SELECTION;

    static {
        SELECTION_MANAGER = ReflectionHelper.getFieldFromClass(SpellWheelOverlay.class, "swsm",
                SpellSelectionManager.class, false);
        WHEEL_SELECTION = ReflectionHelper.getFieldFromClass(SpellWheelOverlay.class, "wheelSelection", int.class,
                false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(SpellWheelOverlay.class, "instance", SpellWheelOverlay.class, true);
    }

    public UntrackedIssue004() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLogout);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clear();
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    // Without the selection, as when the wheel opens. It would be used when the wheel closes
    private void clear() {
        WHEEL_SELECTION.set(SpellWheelOverlay.instance, -1);
        SELECTION_MANAGER.set(SpellWheelOverlay.instance, (SpellSelectionManager) null);
    }
}
