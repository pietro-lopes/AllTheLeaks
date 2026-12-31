package dev.uncandango.alltheleaks.leaks.common.mods.pym;

import com.misterblusky9.pym.internal.physics.ScaledFluidForces;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "pym", versionRange = "[0.8.7,)", description = "Removes unloaded levels from `ScaledFluidForces#ACTIVE`")
public class UntrackedIssue001 {
    public static final VarHandle ACTIVE;

    static {
        ACTIVE = ReflectionHelper.getFieldFromClass(ScaledFluidForces.class, "ACTIVE", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        ((Map<?, ?>) ACTIVE.get()).remove(event.getLevel());
    }
}
