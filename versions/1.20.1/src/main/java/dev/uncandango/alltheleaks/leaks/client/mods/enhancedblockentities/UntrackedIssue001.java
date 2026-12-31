package dev.uncandango.alltheleaks.leaks.client.mods.enhancedblockentities;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import foundationgames.enhancedblockentities.util.WorldUtil;
import net.minecraftforge.common.MinecraftForge;

import java.util.Map;

@Issue(modId = "enhancedblockentities", versionRange = "[0.13.0,)", description = "Clears `WorldUtil#CHUNK_UPDATE_TASKS` on client level update. They only run when their chunk is rebuilt, which never happens for the ones of the old level")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(WorldUtil.class, "CHUNK_UPDATE_TASKS", Map.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearTasks);
    }

    private void clearTasks(UpdateableLevel.RenderEnginesUpdated event) {
        WorldUtil.CHUNK_UPDATE_TASKS.clear();
    }
}
