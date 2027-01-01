package dev.uncandango.alltheleaks.leaks.common.mods.zombiehorsespawn;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.HashMap;
import java.util.Map;

@Issue(modId = "zombiehorsespawn", versionRange = "[5.1,)", suspects = {
        "com.serilum.zombiehorsespawn_common_neoforge.events.ZombieHorseEvent#zombiehorses_per_world",
        "com.serilum.zombiehorsespawn_common_neoforge.events.ZombieHorseEvent#tickdelay_per_world" }, description = "Removes the level from `ZombieHorseEvent#zombiehorses_per_world` and `ZombieHorseEvent#tickdelay_per_world` when it is unloaded")
public class UntrackedIssue001 {
    private static final VarHandle HORSES;
    private static final VarHandle TICK_DELAYS;

    static {
        // The package of older versions is the second one
        var events = ReflectionHelper.getFirstClass(
                "com.serilum.zombiehorsespawn_common_neoforge.events.ZombieHorseEvent",
                "com.natamus.zombiehorsespawn_common_neoforge.events.ZombieHorseEvent");
        HORSES = ReflectionHelper.getFieldFromClass(events, "zombiehorses_per_world", HashMap.class, true);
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
