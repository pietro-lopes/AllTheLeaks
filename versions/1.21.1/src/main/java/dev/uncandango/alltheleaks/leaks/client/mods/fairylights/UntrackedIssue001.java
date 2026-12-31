package dev.uncandango.alltheleaks.leaks.client.mods.fairylights;

import com.rafacasari.fairylights.server.capability.CapabilityHandler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

// Other mods with the same id start at 8.0.0 or don't have this class
@Issue(modId = "fairylights", versionRange = "[1.1.2,8.0.0)", description = "Removes client players from `CapabilityHandler#playerFasteners` when they leave the level, on clone and when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle PLAYER_FASTENERS;

    static {
        PLAYER_FASTENERS = ReflectionHelper.getFieldFromClass(CapabilityHandler.class, "playerFasteners", Map.class,
                true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeLeaving);
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removeOldLevel);
    }

    private void removeLeaving(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide())
            ((Map<?, ?>) PLAYER_FASTENERS.get()).remove(event.getEntity());
    }

    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        ((Map<?, ?>) PLAYER_FASTENERS.get()).remove(event.getOldPlayer());
    }

    // The map has the players of the integrated server too
    @SuppressWarnings("unchecked")
    private void removeOldLevel(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<Player, ?>) PLAYER_FASTENERS.get()).keySet().removeIf(
                player -> player.level().isClientSide() && player.level() != event.getLevel());
    }
}
