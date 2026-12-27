package dev.uncandango.alltheleaks.leaks.common.mods.cfm_wap;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import java.util.Map;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

@Issue(modId = "cfm_wap", versionRange = "[1.2.0,)", description = "Removes unloaded levels from `CircuitBreakerCache#CIRCUIT_BREAKER_BLOCKS`")
public class UntrackedIssue001 {
    private static final VarHandle CIRCUIT_BREAKERS = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("dev.tr3ymix.cfm_wap.blockentity.CircuitBreakerCache"), "CIRCUIT_BREAKER_BLOCKS",
            Map.class, true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        ((Map<?, ?>) CIRCUIT_BREAKERS.get()).remove(event.getLevel());
    }
}
