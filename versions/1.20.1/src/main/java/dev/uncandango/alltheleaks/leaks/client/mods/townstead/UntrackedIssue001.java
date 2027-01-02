package dev.uncandango.alltheleaks.leaks.client.mods.townstead;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "townstead", versionRange = "[0.8.0,)", description = "Clears `StoryClient#baselineLevel` when the client level changes")
public class UntrackedIssue001 {
    private static final VarHandle BASELINE_LEVEL;

    static {
        var storyClient = ReflectionHelper.getClass("com.aetherianartificer.townstead.client.story.StoryClient");
        BASELINE_LEVEL = ReflectionHelper.getFieldFromClass(storyClient, "baselineLevel", Object.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOldLevel);
    }

    private void clearOldLevel(UpdateableLevel.RenderEnginesUpdated event) {
        // Without it, the mod takes the next level that it gets quests for
        if (BASELINE_LEVEL.get() != event.getLevel())
            BASELINE_LEVEL.set((Object) null);
    }
}
