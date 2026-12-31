package dev.uncandango.alltheleaks.leaks.common.mods.fairylights;

import com.rafacasari.fairylights.server.capability.CapabilityHandler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

// Other mods with the same id start at 8.0.0 or don't have this class
@Issue(modId = "fairylights", versionRange = "[1.1.2,8.0.0)", description = "Removes the old player from `CapabilityHandler#playerFasteners` on clone")
public class UntrackedIssue001 {
    public static final VarHandle PLAYER_FASTENERS;

    static {
        PLAYER_FASTENERS = ReflectionHelper.getFieldFromClass(CapabilityHandler.class, "playerFasteners", Map.class,
                true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::removeOldPlayer);
    }

    // The mod does it on logout. Not when leaving the level, the same player can take a light to another dimension
    private void removeOldPlayer(PlayerEvent.Clone event) {
        ((Map<?, ?>) PLAYER_FASTENERS.get()).remove(event.getOriginal());
    }
}
