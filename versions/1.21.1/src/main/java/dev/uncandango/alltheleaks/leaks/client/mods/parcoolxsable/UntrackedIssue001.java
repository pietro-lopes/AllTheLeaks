package dev.uncandango.alltheleaks.leaks.client.mods.parcoolxsable;

import dev.parcoolxsable.ship.Ships;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "parcoolxsable", versionRange = "[1.0.0,)", suspects = "dev.parcoolxsable.ship.Ships$Memo#entity", description = "Clears `Ships#MEMO` of the render thread on client level update and on clone")
public class UntrackedIssue001 {
    public static final VarHandle MEMO;

    static {
        MEMO = ReflectionHelper.getFieldFromClass(Ships.class, "MEMO", ThreadLocal.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    // It only saves the result of the last lookup, the mod does it again when it is missing
    private static void clearMemo() {
        ((ThreadLocal<?>) MEMO.get()).remove();
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clearMemo();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearMemo();
    }
}
