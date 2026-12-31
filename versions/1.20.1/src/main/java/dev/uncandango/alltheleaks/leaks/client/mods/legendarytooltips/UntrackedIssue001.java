package dev.uncandango.alltheleaks.leaks.client.mods.legendarytooltips;

import com.anthonyhilyard.legendarytooltips.config.LegendaryTooltipsConfig;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "legendarytooltips", versionRange = "[1.4.2,)", description = "Clears `LegendaryTooltipsConfig#frameDefinitionCache` on client level update and clone. It holds every item stack with a tooltip, and mods such as Apoli link them to an entity")
public class UntrackedIssue001 {
    public static final VarHandle FRAME_DEFINITION_CACHE;

    static {
        FRAME_DEFINITION_CACHE = ReflectionHelper.getFieldFromClass(LegendaryTooltipsConfig.class,
                "frameDefinitionCache", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clearCache();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearCache();
    }

    private void clearCache() {
        ((Map<?, ?>) FRAME_DEFINITION_CACHE.get()).clear();
    }
}
