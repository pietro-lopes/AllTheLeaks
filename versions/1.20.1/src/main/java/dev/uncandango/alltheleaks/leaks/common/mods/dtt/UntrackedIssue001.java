package dev.uncandango.alltheleaks.leaks.common.mods.dtt;

import com.ferreusveritas.dynamictrees.block.leaves.DynamicLeavesBlock;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Arrays;

// The class of the cache is an inner class of a mixin, its name changes with every start of the game
@Issue(modId = "dtt", versionRange = "[1.0.1,)", mixins = "main.DynamicTreeFeatureMixin", description = "Clears the levels of `DynamicLeavesBlock$HydrationCache`, which the mod adds and keeps for each thread, after a tree is generated and when a level unloads")
public class UntrackedIssue001 {
    public static final VarHandle HYDRATION_CACHE;
    public static final VarHandle LEVELS;

    static {
        HYDRATION_CACHE = ReflectionHelper.getFieldFromClass(DynamicLeavesBlock.class, "DTT$HYDRATION_CACHE",
                ThreadLocal.class, true);
        LEVELS = ReflectionHelper.getFieldFromClass(((ThreadLocal<?>) HYDRATION_CACHE.get()).get().getClass(),
                "levels", Object[].class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUnload);
    }

    // It is called by the thread of the level. Other threads only generate trees
    private void clearOnLevelUnload(LevelEvent.Unload event) {
        clear();
    }

    public static void clear() {
        Arrays.fill((Object[]) LEVELS.get(((ThreadLocal<?>) HYDRATION_CACHE.get()).get()), null);
    }
}
