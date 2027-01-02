package dev.uncandango.alltheleaks.leaks.common.mods.shieldgrid;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.Map;

@Issue(modId = "shieldgrid", versionRange = "[1.0.0,)", description = "Removes unloaded levels from `ShieldRegistry#ACTIVE_SHIELDS`, the shields in its values hold the weak keys")
public class UntrackedIssue001 {
    private static final Map<?, ?> ACTIVE_SHIELDS;

    static {
        var registry = ReflectionHelper.getClass("com.munur35.modum.shield.ShieldRegistry");
        ACTIVE_SHIELDS = (Map<?, ?>) ReflectionHelper.getFieldFromClass(registry, "ACTIVE_SHIELDS", Map.class, true)
                .get();
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        ACTIVE_SHIELDS.remove(event.getLevel());
    }
}
