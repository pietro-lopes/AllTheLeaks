package dev.uncandango.alltheleaks.leaks.common.mods.simulated;

import dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorBlockEntity;
import dev.simulated_team.simulated.content.blocks.redstone_magnet.MagnetMap;
import dev.simulated_team.simulated.content.blocks.redstone_magnet.RedstoneMagnetBlockEntity;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "simulated", versionRange = "[1.3.3,)", description = "Removes unloaded levels from `MagnetMap#pairMap`. It has weak keys, but the pairs hold the level too")
public class UntrackedIssue001 {
    public static final VarHandle MAGNET_CONTROLLER;
    public static final VarHandle GLOBAL_REDSTONE_MAGNET_MAP;
    public static final VarHandle PAIR_MAP;

    static {
        MAGNET_CONTROLLER = ReflectionHelper.getFieldFromClass(DockingConnectorBlockEntity.class, "MAGNET_CONTROLLER",
                MagnetMap.class, true);
        GLOBAL_REDSTONE_MAGNET_MAP = ReflectionHelper.getFieldFromClass(RedstoneMagnetBlockEntity.class,
                "GLOBAL_REDSTONE_MAGNET_MAP", MagnetMap.class, true);
        PAIR_MAP = ReflectionHelper.getFieldFromClass(MagnetMap.class, "pairMap", Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        for (var magnets : List.of(MAGNET_CONTROLLER, GLOBAL_REDSTONE_MAGNET_MAP))
            ((Map<?, ?>) PAIR_MAP.get((MagnetMap<?>) magnets.get())).remove(event.getLevel());
    }
}
