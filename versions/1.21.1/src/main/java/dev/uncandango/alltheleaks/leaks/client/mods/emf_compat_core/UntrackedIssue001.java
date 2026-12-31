package dev.uncandango.alltheleaks.leaks.client.mods.emf_compat_core;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import strm.emfcompat.core.SubLevelHeight;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "emf_compat_core", versionRange = "[2.4.0,)", description = "Clears `SubLevelHeight#RIDES` when the client level changes, its values hold the level and with it the weak keys")
public class UntrackedIssue001 {
    public static final VarHandle RIDES;

    static {
        RIDES = ReflectionHelper.getFieldFromClass(SubLevelHeight.class, "RIDES", Map.class, true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearRides);
    }

    // The mod starts again for each entity in a new level anyway
    private void clearRides(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) RIDES.get()).clear();
    }
}
