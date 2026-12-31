package dev.uncandango.alltheleaks.leaks.common.mods.simplybows;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import net.sweenus.simplybows.world.BeeChaosHoneyStormManager;
import net.sweenus.simplybows.world.BeeGraceShieldManager;
import net.sweenus.simplybows.world.BeeHiveSwarmManager;
import net.sweenus.simplybows.world.BlossomChaosKoiManager;
import net.sweenus.simplybows.world.BlossomStormManager;
import net.sweenus.simplybows.world.BubbleChaosWaveManager;
import net.sweenus.simplybows.world.BubbleColumnFieldManager;
import net.sweenus.simplybows.world.CosmicGraceTrailManager;
import net.sweenus.simplybows.world.CosmicOrbitManager;
import net.sweenus.simplybows.world.EarthChaosSunderManager;
import net.sweenus.simplybows.world.EarthSpikeFieldManager;
import net.sweenus.simplybows.world.EchoChaosBlackHoleManager;
import net.sweenus.simplybows.world.IceChaosWallManager;
import net.sweenus.simplybows.world.VineFlowerFieldManager;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "simplybows", versionRange = "[0.1.4,)", description = "Removes unloaded levels from the maps of the bow effects, such as `EarthChaosSunderManager#NEXT_ORPHAN_VISUAL_CLEANUP_TICK`",
        suspects = {"net.sweenus.simplybows.world.BeeChaosHoneyStormManager#ACTIVE_STORMS",
                "net.sweenus.simplybows.world.BeeGraceShieldManager#ACTIVE_SHIELDS",
                "net.sweenus.simplybows.world.BeeHiveSwarmManager#ACTIVE_HIVES",
                "net.sweenus.simplybows.world.BlossomChaosKoiManager#ACTIVE_EFFECTS",
                "net.sweenus.simplybows.world.BlossomStormManager#ACTIVE_STORMS",
                "net.sweenus.simplybows.world.BubbleChaosWaveManager#ACTIVE_WAVES",
                "net.sweenus.simplybows.world.BubbleColumnFieldManager#ACTIVE_COLUMNS",
                "net.sweenus.simplybows.world.CosmicGraceTrailManager#ACTIVE_FIELDS",
                "net.sweenus.simplybows.world.CosmicGraceTrailManager#ACTIVE_COCOONS",
                "net.sweenus.simplybows.world.CosmicOrbitManager#ACTIVE_ORBITS",
                "net.sweenus.simplybows.world.EarthChaosSunderManager#ACTIVE_FIELDS",
                "net.sweenus.simplybows.world.EarthChaosSunderManager#NEXT_ORPHAN_VISUAL_CLEANUP_TICK",
                "net.sweenus.simplybows.world.EarthSpikeFieldManager#ACTIVE_FIELDS",
                "net.sweenus.simplybows.world.EchoChaosBlackHoleManager#ACTIVE_BLACK_HOLES",
                "net.sweenus.simplybows.world.IceChaosWallManager#ACTIVE_WALLS",
                "net.sweenus.simplybows.world.VineFlowerFieldManager#ACTIVE_FIELDS"})
public class UntrackedIssue001 {
    private static final List<VarHandle> OF_LEVELS;

    static {
        OF_LEVELS = List.of(
                ReflectionHelper.getFieldFromClass(BeeChaosHoneyStormManager.class, "ACTIVE_STORMS", Map.class, true),
                ReflectionHelper.getFieldFromClass(BeeGraceShieldManager.class, "ACTIVE_SHIELDS", Map.class, true),
                ReflectionHelper.getFieldFromClass(BeeHiveSwarmManager.class, "ACTIVE_HIVES", Map.class, true),
                ReflectionHelper.getFieldFromClass(BlossomChaosKoiManager.class, "ACTIVE_EFFECTS", Map.class, true),
                ReflectionHelper.getFieldFromClass(BlossomStormManager.class, "ACTIVE_STORMS", Map.class, true),
                ReflectionHelper.getFieldFromClass(BubbleChaosWaveManager.class, "ACTIVE_WAVES", Map.class, true),
                ReflectionHelper.getFieldFromClass(BubbleColumnFieldManager.class, "ACTIVE_COLUMNS", Map.class, true),
                ReflectionHelper.getFieldFromClass(CosmicGraceTrailManager.class, "ACTIVE_FIELDS", Map.class, true),
                ReflectionHelper.getFieldFromClass(CosmicGraceTrailManager.class, "ACTIVE_COCOONS", Map.class, true),
                ReflectionHelper.getFieldFromClass(CosmicOrbitManager.class, "ACTIVE_ORBITS", Map.class, true),
                ReflectionHelper.getFieldFromClass(EarthChaosSunderManager.class, "ACTIVE_FIELDS", Map.class, true),
                ReflectionHelper.getFieldFromClass(EarthChaosSunderManager.class, "NEXT_ORPHAN_VISUAL_CLEANUP_TICK", Map.class, true),
                ReflectionHelper.getFieldFromClass(EarthSpikeFieldManager.class, "ACTIVE_FIELDS", Map.class, true),
                ReflectionHelper.getFieldFromClass(EchoChaosBlackHoleManager.class, "ACTIVE_BLACK_HOLES", Map.class, true),
                ReflectionHelper.getFieldFromClass(IceChaosWallManager.class, "ACTIVE_WALLS", Map.class, true),
                ReflectionHelper.getFieldFromClass(VineFlowerFieldManager.class, "ACTIVE_FIELDS", Map.class, true));
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        for (var map : OF_LEVELS)
            ((Map<?, ?>) map.get()).remove(event.getLevel());
    }
}
