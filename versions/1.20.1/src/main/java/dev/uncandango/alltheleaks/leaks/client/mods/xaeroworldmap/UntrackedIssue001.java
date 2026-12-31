package dev.uncandango.alltheleaks.leaks.client.mods.xaeroworldmap;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import xaero.common.minimap.waypoints.WaypointWorld;
import xaero.map.mods.SupportMods;
import xaero.map.mods.SupportXaeroMinimap;

import java.lang.invoke.VarHandle;

@Issue(modId = "xaeroworldmap", versionRange = "[1.47.0,)", extraModDep = "xaerominimap", extraModDepVersions = "[24.7.1,)", description = "Clears the waypoint worlds of `SupportXaeroMinimap` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle MOUSE_BLOCK_WAYPOINT_WORLD;
    public static final VarHandle RIGHT_CLICK_WAYPOINT_WORLD;

    static {
        MOUSE_BLOCK_WAYPOINT_WORLD = ReflectionHelper.getFieldFromClass(SupportXaeroMinimap.class,
                "mouseBlockWaypointWorld", WaypointWorld.class, false);
        RIGHT_CLICK_WAYPOINT_WORLD = ReflectionHelper.getFieldFromClass(SupportXaeroMinimap.class,
                "rightClickWaypointWorld", WaypointWorld.class, false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(SupportMods.class, "xaeroMinimap", SupportXaeroMinimap.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clear);
    }

    private void clear(UpdateableLevel.RenderEnginesUpdated event) {
        var support = SupportMods.xaeroMinimap;
        if (support == null)
            return;
        MOUSE_BLOCK_WAYPOINT_WORLD.set(support, (WaypointWorld) null);
        RIGHT_CLICK_WAYPOINT_WORLD.set(support, (WaypointWorld) null);
    }
}
