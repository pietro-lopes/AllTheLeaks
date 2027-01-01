package dev.uncandango.alltheleaks.leaks.common.mods.amber;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "amber", versionRange = "[11.7.1,)", description = "Clears `NeoForgeAmberEventHandlers$EventHandlerServer#RESPAWN_ORIGINALS` after a respawn")
public class UntrackedIssue001 {
    public static final VarHandle RESPAWN_ORIGINALS;

    static {
        // By name, the class is not public
        var clazz = ReflectionHelper
                .getClass("com.iamkaf.amber.platform.NeoForgeAmberEventHandlers$EventHandlerServer");
        RESPAWN_ORIGINALS = ReflectionHelper.getFieldFromClass(clazz, "RESPAWN_ORIGINALS", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(EventPriority.LOWEST, this::clearOriginals);
    }

    // The new player gets the id of the old one after the clone event. That changes its hash code, so the mod does not
    // find it anymore. Both events are posted by the same respawn, nothing else can be waiting in the map.
    private void clearOriginals(PlayerEvent.PlayerRespawnEvent event) {
        ((Map<?, ?>) RESPAWN_ORIGINALS.get()).clear();
    }
}
