package dev.uncandango.alltheleaks.leaks.common.mods.arknights_endfield;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "arknights_endfield", versionRange = "[1.6.0-1.20.1-beta,)", description = "Removes unloaded server level from `ConduitNetworkManager#INSTANCES` and `EnvironmentManager#MANAGERS`")
public class UntrackedIssue002 {
    public static final VarHandle INSTANCES;
    public static final VarHandle MANAGERS;

    // The version we compile against doesn't have these classes
    static {
        INSTANCES = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.besson.endfield.util.conduit.ConduitNetworkManager"), "INSTANCES",
                Map.class, true);
        MANAGERS = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.besson.endfield.environment.EnvironmentManager"), "MANAGERS", Map.class,
                true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnUnload);
    }

    // The maps have weak keys, but their values hold the level too
    private void clearOnUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ((Map<?, ?>) INSTANCES.get()).remove(level);
            ((Map<?, ?>) MANAGERS.get()).remove(level);
        }
    }
}
