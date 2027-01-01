package dev.uncandango.alltheleaks.leaks.common.mods.skeletonhorsespawn;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.HashMap;
import java.util.Map;

@Issue(modId = "skeletonhorsespawn", versionRange = "[4.0,)", suspects = {
        "com.serilum.skeletonhorsespawn_common_neoforge.events.SkeletonHorseEvent#skeletonhorses_per_world",
        "com.serilum.skeletonhorsespawn_common_neoforge.events.SkeletonHorseEvent#tickdelay_per_world" }, description = "Removes the level from `SkeletonHorseEvent#skeletonhorses_per_world` and `SkeletonHorseEvent#tickdelay_per_world` when it is unloaded")
public class UntrackedIssue001 {
    private static final VarHandle HORSES;
    private static final VarHandle TICK_DELAYS;

    static {
        // The package of older versions is the second one
        var events = ReflectionHelper.getFirstClass(
                "com.serilum.skeletonhorsespawn_common_neoforge.events.SkeletonHorseEvent",
                "com.natamus.skeletonhorsespawn_common_neoforge.events.SkeletonHorseEvent");
        HORSES = ReflectionHelper.getFieldFromClass(events, "skeletonhorses_per_world", HashMap.class, true);
        TICK_DELAYS = ReflectionHelper.getFieldFromClass(events, "tickdelay_per_world", HashMap.class, true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::forgetLevel);
    }

    private void forgetLevel(LevelEvent.Unload event) {
        // Both maps only have server levels
        if (event.getLevel() instanceof ServerLevel level) {
            ((Map<?, ?>) HORSES.get()).remove(level);
            ((Map<?, ?>) TICK_DELAYS.get()).remove(level);
        }
    }
}
