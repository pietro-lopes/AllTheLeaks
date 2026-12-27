package dev.uncandango.alltheleaks.leaks.common.mods.treeharvester;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import java.util.HashMap;
import java.util.Map;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

@Issue(modId = "treeharvester", versionRange = "[10.3,)", description = "Removes unloaded levels from `Variables#processTickLeaves` and `Variables#processBreakLeaves`")
public class UntrackedIssue001 {
    private static final VarHandle TICK_LEAVES = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.serilum.treeharvester_common_forge.data.Variables"), "processTickLeaves",
            HashMap.class, true);
    private static final VarHandle BREAK_LEAVES = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.serilum.treeharvester_common_forge.data.Variables"), "processBreakLeaves",
            HashMap.class, true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        ((Map<?, ?>) TICK_LEAVES.get()).remove(event.getLevel());
        ((Map<?, ?>) BREAK_LEAVES.get()).remove(event.getLevel());
    }
}
