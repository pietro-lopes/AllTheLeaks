package dev.uncandango.alltheleaks.leaks.common.mods.unium;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.util.thread.BlockableEventLoop;
import space.yuna.boost.DirectMain;

import java.lang.invoke.VarHandle;
import java.util.List;

@Issue(modId = "unium", versionRange = "[2.0.1,)", mixins = "main.UniumChunkMapMixin", description = "Removes the lane of a closed level from `DirectMain#LANES`, the mod only clears them when the server starts or stops")
public class UntrackedIssue001 {
    private static final VarHandle LANES;
    private static final VarHandle MAIN;

    static {
        LANES = ReflectionHelper.getFieldFromClass(DirectMain.class, "LANES", List.class, true);
        MAIN = ReflectionHelper.getFieldFromClass(ReflectionHelper.getPrivateClass(DirectMain.class,
                "space.yuna.boost.DirectMain$Lane"), "main",
                BlockableEventLoop.class, false);
    }

    public static void removeLane(BlockableEventLoop<Runnable> mainThreadExecutor) {
        ((List<?>) LANES.get()).removeIf(lane -> MAIN.get(lane) == mainThreadExecutor);
    }
}
