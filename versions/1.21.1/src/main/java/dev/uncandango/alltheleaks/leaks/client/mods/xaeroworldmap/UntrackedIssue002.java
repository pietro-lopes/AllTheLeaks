package dev.uncandango.alltheleaks.leaks.client.mods.xaeroworldmap;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import xaero.map.WorldMap;
import xaero.map.element.HoveredMapElementHolder;
import xaero.map.element.MapElementRenderHandler;

import java.lang.invoke.VarHandle;

@Issue(modId = "xaeroworldmap", versionRange = "[1.47.0,)", description = "Clears the last hovered element of `MapElementRenderHandler` when the client level changes, it can be an entity")
public class UntrackedIssue002 {
    public static final VarHandle PREVIOUS_HOVERED;
    public static final VarHandle WORKING_HOVERED;

    static {
        PREVIOUS_HOVERED = ReflectionHelper.getFieldFromClass(MapElementRenderHandler.class, "previousHovered",
                HoveredMapElementHolder.class, false);
        WORKING_HOVERED = ReflectionHelper.getFieldFromClass(MapElementRenderHandler.class, "workingHovered",
                Object.class, false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(WorldMap.class, "mapElementRenderHandler", MapElementRenderHandler.class,
                true);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clear);
    }

    private void clear(UpdateableLevel.RenderEnginesUpdated event) {
        var handler = WorldMap.mapElementRenderHandler;
        if (handler == null)
            return;
        PREVIOUS_HOVERED.set(handler, (HoveredMapElementHolder<?, ?>) null);
        WORKING_HOVERED.set(handler, (Object) null);
    }
}
