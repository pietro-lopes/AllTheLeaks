package dev.uncandango.alltheleaks.leaks.common.mods.powergrid;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.patryk3211.powergrid.network.packets.NegotiateSyncC2SPacket;

import java.util.Map;

@Issue(modId = "powergrid", versionRange = "[0.5.5,)", description = "Removes the old player from `NegotiateSyncC2SPacket#SYNC_TYPES` on clone")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(NegotiateSyncC2SPacket.class, "SYNC_TYPES", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOldPlayer);
    }

    // The mod compares by reference and only removes the player that logs out, which is another one after a respawn
    private void removeOldPlayer(PlayerEvent.Clone event) {
        NegotiateSyncC2SPacket.SYNC_TYPES.remove(event.getOriginal());
    }
}
