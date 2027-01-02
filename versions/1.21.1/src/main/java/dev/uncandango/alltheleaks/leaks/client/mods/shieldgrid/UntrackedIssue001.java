package dev.uncandango.alltheleaks.leaks.client.mods.shieldgrid;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Map;

@Issue(modId = "shieldgrid", versionRange = "[1.0.0,)", description = "Removes the old levels from `SableClientShieldSync#LAST_SYNCED` when the client level changes")
public class UntrackedIssue001 {
    private static final Map<?, ?> LAST_SYNCED;

    static {
        var sync = ReflectionHelper.getClass("com.munur35.modum.client.shield.SableClientShieldSync");
        LAST_SYNCED = (Map<?, ?>) ReflectionHelper.getFieldFromClass(sync, "LAST_SYNCED", Map.class, true).get();
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::removeOldLevels);
    }

    private void removeOldLevels(UpdateableLevel.RenderEnginesUpdated event) {
        LAST_SYNCED.keySet().removeIf(level -> level != event.getLevel());
    }
}
