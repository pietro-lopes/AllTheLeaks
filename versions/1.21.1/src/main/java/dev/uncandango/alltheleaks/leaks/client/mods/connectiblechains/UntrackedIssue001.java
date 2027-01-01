package dev.uncandango.alltheleaks.leaks.client.mods.connectiblechains;

import com.evandev.connectiblechains.client.ChainWobble;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "connectiblechains", versionRange = "[2.5.0,2.7.0)", description = "Clears `ChainWobble#trackedPlayer` on client player clone and when leaving. Fixed by the mod in 2.7.0")
public class UntrackedIssue001 {
    private static final VarHandle TRACKED_PLAYER;

    static {
        TRACKED_PLAYER = ReflectionHelper.getFieldFromClass(ChainWobble.class, "trackedPlayer", LocalPlayer.class,
                true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLeave);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clear();
    }

    private void clearOnLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        // The next frame sets it to the new player
        TRACKED_PLAYER.set((LocalPlayer) null);
    }
}
