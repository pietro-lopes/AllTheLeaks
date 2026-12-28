package dev.uncandango.alltheleaks.leaks.client.mods.oritech;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(issueId = "#893", modId = "oritech", versionRange = "[1.2.8,)", description = "Clears `ZiplineFxHandler#ACTIVE_SOUNDS` on client level update and removes the old player from it on clone")
public class Issue893 {
    public static final VarHandle ACTIVE_SOUNDS;

    static {
        // By name, 1.21.1 is compiled with a version that does not have it yet
        var clazz = ReflectionHelper.getClass("rearth.oritech.client.cablesurfer.ZiplineFxHandler");
        ACTIVE_SOUNDS = ReflectionHelper.getFieldFromClass(clazz, "ACTIVE_SOUNDS", Map.class, true);
    }

    public Issue893() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearSounds);
        gameBus.addListener(this::removeOldPlayer);
    }

    // Minecraft has dropped every sound by now, so they never tick again to notice that they should stop
    private void clearSounds(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) ACTIVE_SOUNDS.get()).clear();
    }

    // A sound that never started, like with the volume at zero, stays after a respawn in the same dimension
    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        ((Map<?, ?>) ACTIVE_SOUNDS.get()).remove(event.getOldPlayer().getUUID());
    }
}
