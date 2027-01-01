package dev.uncandango.alltheleaks.leaks.common.mods.parcoolxsable;

import dev.parcoolxsable.ship.Ships;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "parcoolxsable", versionRange = "[1.0.0,)", suspects = "dev.parcoolxsable.ship.Ships$Memo#entity", description = "Clears `Ships#MEMO` of the server thread after a respawn and on logout")
public class UntrackedIssue001 {
    public static final VarHandle MEMO;

    static {
        MEMO = ReflectionHelper.getFieldFromClass(Ships.class, "MEMO", ThreadLocal.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnRespawn);
        gameBus.addListener(this::clearOnLogout);
    }

    // It only saves the result of the last lookup, the mod does it again when it is missing
    private static void clearMemo() {
        ((ThreadLocal<?>) MEMO.get()).remove();
    }

    private void clearOnRespawn(PlayerEvent.PlayerRespawnEvent event) {
        clearMemo();
    }

    private void clearOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        clearMemo();
    }
}
