package dev.uncandango.alltheleaks.leaks.common.mods.createthrusters;

import com.rieno.gadgetsandgizmos.content.BlackstonePipeBlockEntity;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "createthrusters", versionRange = "[2.2.4,)", description = "Removes the level from `BlackstonePipeBlockEntity#FRAMES` when it unloads")
public class UntrackedIssue002 {
    public static final VarHandle FRAMES;

    static {
        FRAMES = ReflectionHelper.getFieldFromClass(BlackstonePipeBlockEntity.class, "FRAMES", Map.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeLevel);
    }

    // The keys are weak, but the pipes in the values hold the level too
    private void removeLevel(LevelEvent.Unload event) {
        var frames = (Map<?, ?>) FRAMES.get();
        // The mod uses the same lock, the client and the server thread share this map
        synchronized (frames) {
            frames.remove(event.getLevel());
        }
    }
}
