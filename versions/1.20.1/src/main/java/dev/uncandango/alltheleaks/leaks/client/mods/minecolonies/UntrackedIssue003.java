package dev.uncandango.alltheleaks.leaks.client.mods.minecolonies;

import com.minecolonies.core.client.render.worldevent.WorldEventContext;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "minecolonies", versionRange = "*", description = "Clears level, player and nearest colony from `WorldEventContext#INSTANCE` on client level update")
public class UntrackedIssue003 {
    public UntrackedIssue003() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearContext);
    }

    private void clearContext(UpdateableLevel.RenderEnginesUpdated event) {
        var context = WorldEventContext.INSTANCE;
        context.clientLevel = null;
        context.clientPlayer = null;
        context.nearestColony = null;
    }
}
