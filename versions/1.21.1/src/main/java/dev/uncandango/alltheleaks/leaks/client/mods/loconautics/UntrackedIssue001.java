package dev.uncandango.alltheleaks.leaks.client.mods.loconautics;

import com.lycoris.loconautics.trainphysics.rail.RailSeams;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "loconautics", versionRange = "[0.1.1BETA,)", description = "Removes the old levels from `RailSeams#CLIENT_LEVELS` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle CLIENT_LEVELS;

    static {
        CLIENT_LEVELS = ReflectionHelper.getFieldFromClass(RailSeams.class, "CLIENT_LEVELS", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOldLevels);
    }

    // The mod only clears it on disconnect, so it keeps the last level of each dimension
    private void removeOldLevels(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) CLIENT_LEVELS.get()).values().removeIf(level -> level != event.getLevel());
    }
}
