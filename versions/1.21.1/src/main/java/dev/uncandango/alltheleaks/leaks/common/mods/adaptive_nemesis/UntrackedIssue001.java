package dev.uncandango.alltheleaks.leaks.common.mods.adaptive_nemesis;

import com.adaptive_nemesis.adaptive_nemesismod.enemy.EnemyScalingHandler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "adaptive_nemesis", versionRange = "[1.1.1,)", description = "Removes unloaded levels from `EnemyScalingHandler#playerSpatialIndex`, the players in its values hold the weak keys")
public class UntrackedIssue001 {
    public static final VarHandle PLAYER_SPATIAL_INDEX;

    static {
        PLAYER_SPATIAL_INDEX = ReflectionHelper.getFieldFromClass(EnemyScalingHandler.class, "playerSpatialIndex",
                Map.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(EnemyScalingHandler.class, "getInstance",
                MethodType.methodType(EnemyScalingHandler.class), true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide())
            ((Map<?, ?>) PLAYER_SPATIAL_INDEX.get(EnemyScalingHandler.getInstance())).remove(event.getLevel());
    }
}
