package dev.uncandango.alltheleaks.leaks.client.mods.xaerominimap;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import xaero.common.XaeroMinimapSession;
import xaero.common.minimap.waypoints.WaypointsManager;
import xaero.hud.minimap.radar.RadarSession;
import xaero.hud.minimap.radar.state.RadarStateUpdater;
import xaero.hud.minimap.waypoint.DestinationHandler;
import xaero.hud.minimap.waypoint.WaypointSession;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "xaerominimap", versionRange = "[24.7.1,)", description = "Clears the last rendered entity of `RadarStateUpdater` and `DestinationHandler` on client player clone", suspects = "xaero.hud.minimap.radar.state.RadarStateUpdater#lastRenderEntity")
public class UntrackedIssue001 {
    public static final VarHandle RENDER_ENTITY;

    static {
        RENDER_ENTITY = ReflectionHelper.getFieldFromClass(DestinationHandler.class, "renderEntity", Entity.class,
                false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(XaeroMinimapSession.class, "getCurrentSession",
                MethodType.methodType(XaeroMinimapSession.class), true);
        ReflectionHelper.getMethodFromClass(XaeroMinimapSession.class, "getWaypointsManager",
                MethodType.methodType(WaypointsManager.class), false);
        ReflectionHelper.getMethodFromClass(WaypointsManager.class, "getRadarSession",
                MethodType.methodType(RadarSession.class), false);
        ReflectionHelper.getMethodFromClass(WaypointsManager.class, "getWaypointSession",
                MethodType.methodType(WaypointSession.class), false);
        ReflectionHelper.getMethodFromClass(RadarSession.class, "getStateUpdater",
                MethodType.methodType(RadarStateUpdater.class), false);
        ReflectionHelper.getMethodFromClass(RadarStateUpdater.class, "setLastRenderViewEntity",
                MethodType.methodType(void.class, Entity.class), false);
        ReflectionHelper.getMethodFromClass(WaypointSession.class, "getDestinationHandler",
                MethodType.methodType(DestinationHandler.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearRenderEntity);
    }

    // Both are only set again when the minimap or the waypoints are drawn, which can be hidden
    @SuppressWarnings("deprecation")
    private void clearRenderEntity(ClientPlayerNetworkEvent.Clone event) {
        var session = XaeroMinimapSession.getCurrentSession();
        if (session == null || session.getWaypointsManager() == null)
            return;
        var minimap = session.getWaypointsManager();
        minimap.getRadarSession().getStateUpdater().setLastRenderViewEntity(null);
        RENDER_ENTITY.set(minimap.getWaypointSession().getDestinationHandler(), (Entity) null);
    }
}
