package dev.uncandango.alltheleaks.leaks.common.mods.loconautics;

import com.lycoris.loconautics.common.sable.SubLevelBlocks;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "loconautics", versionRange = "[0.1.1BETA,)", description = "Removes the sub levels of unloaded levels from `SubLevelBlocks#CACHE`")
public class UntrackedIssue001 {
    public static final VarHandle CACHE;
    public static final MethodHandle GET_LEVEL;

    static {
        CACHE = ReflectionHelper.getFieldFromClass(SubLevelBlocks.class, "CACHE", Map.class, true);
        // By name, a superclass is in a jar inside of the one of Sable
        GET_LEVEL = ReflectionHelper.getMethodFromClass(
                ReflectionHelper.getClass("dev.ryanhcode.sable.sublevel.SubLevel"), "getLevel",
                MethodType.methodType(Level.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeSubLevels);
    }

    // The keys are weak, but the block entities in the values hold their level, which holds the keys.
    // The client and the server share this synchronized map
    private void removeSubLevels(LevelEvent.Unload event) {
        var cache = (Map<?, ?>) CACHE.get();
        synchronized (cache) {
            cache.keySet().removeIf(subLevel -> levelOf(subLevel) == event.getLevel());
        }
    }

    private static Level levelOf(Object subLevel) {
        try {
            return (Level) GET_LEVEL.invoke(subLevel);
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Failed to get the level of a sub level", e);
            return null;
        }
    }
}
