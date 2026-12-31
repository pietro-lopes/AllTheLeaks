package dev.uncandango.alltheleaks.leaks.client.mods.create_submarine;

import com.maxenonyme.highseas.sail.BoatClassifier;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "create_submarine", versionRange = "[3.4.8,)", description = "Removes the old client levels from `BoatClassifier#CACHE` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle CACHE;

    static {
        CACHE = ReflectionHelper.getFieldFromClass(BoatClassifier.class, "CACHE", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOldLevels);
    }

    // It has the levels of the server too
    private void removeOldLevels(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) CACHE.get()).keySet().removeIf(level -> level instanceof ClientLevel && level != event.getLevel());
    }
}
