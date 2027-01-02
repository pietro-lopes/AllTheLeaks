package dev.uncandango.alltheleaks.leaks.client.mods.epicfight;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.util.Map;

@Issue(modId = "epicfight", versionRange = "[20.14.1,)", description = "Clears `FakeLevel#FAKE_PLAYERS` when the client level changes")
public class UntrackedIssue001 {
    private static final Map<?, ?> FAKE_PLAYERS;

    static {
        var owner = ReflectionHelper.getClass("yesman.epicfight.client.world.util.FakeLevel");
        FAKE_PLAYERS = (Map<?, ?>) ReflectionHelper.getFieldFromClass(owner, "FAKE_PLAYERS", Map.class, true).get();
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOldLevel);
    }

    private void clearOldLevel(UpdateableLevel.RenderEnginesUpdated event) {
        // The mod makes the fake level of the current one right before it asks for a player
        FAKE_PLAYERS.clear();
    }
}
