package dev.uncandango.alltheleaks.leaks.client.mods.forge;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

@Issue(modId = "forge", issueId = "eventbus-#39", versionRange = "[47.2,47.4.16)", description = "Regenerate listeners cache on client level update")
public class Issue39 {
    public Issue39() {
        var gameBus = MinecraftForge.EVENT_BUS;
        // Lowest so listeners unregistered by other fixes on this event are included
        gameBus.addListener(EventPriority.LOWEST, this::rebuildListenersCache);
    }

    private void rebuildListenersCache(UpdateableLevel.RenderEnginesUpdated event) {
        dev.uncandango.alltheleaks.leaks.common.mods.forge.Issue39.rebuildListenersCache();
    }
}
