package dev.uncandango.alltheleaks.leaks.common.mods.areas;

import com.serilum.areas_common_forge.data.AreaVariables;
import com.serilum.areas_common_forge.events.AreaEvent;
import com.serilum.areas_common_forge.objects.AreaObject;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Issue(modId = "areas", versionRange = "[7.0,)", description = "Removes the unloaded level from `AreaVariables#areaObjects`, `AreaVariables#newSignsToCheck`, `AreaVariables#newSignChecksLeft`, `AreaVariables#enteredAreas` and `AreaEvent#tickDelayPerLevel`")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(AreaVariables.class, "areaObjects", HashMap.class, true);
        ReflectionHelper.getFieldFromClass(AreaVariables.class, "newSignsToCheck", HashMap.class, true);
        ReflectionHelper.getFieldFromClass(AreaVariables.class, "newSignChecksLeft", HashMap.class, true);
        ReflectionHelper.getFieldFromClass(AreaVariables.class, "enteredAreas", CopyOnWriteArrayList.class, true);
        ReflectionHelper.getFieldFromClass(AreaEvent.class, "tickDelayPerLevel", HashMap.class, true);
        ReflectionHelper.getFieldFromClass(AreaObject.class, "level", Level.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeUnloadedLevel);
    }

    private void removeUnloadedLevel(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof Level level))
            return;
        // Areas of another level are forgotten by its next client tick anyway, but that looks for their signs in the
        // old
        // level when it is still the current one, and there is no tick without a player
        AreaVariables.enteredAreas.removeIf(area -> area.level == level);
        AreaVariables.areaObjects.remove(level);
        AreaVariables.newSignsToCheck.remove(level);
        AreaVariables.newSignChecksLeft.remove(level);
        AreaEvent.tickDelayPerLevel.remove(level);
    }
}
