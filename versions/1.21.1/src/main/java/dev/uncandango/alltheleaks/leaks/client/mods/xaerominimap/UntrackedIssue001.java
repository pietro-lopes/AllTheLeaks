package dev.uncandango.alltheleaks.leaks.client.mods.xaerominimap;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import xaero.common.XaeroMinimapSession;
import xaero.hud.minimap.waypoint.DestinationHandler;

import java.lang.invoke.VarHandle;

@Issue(modId = "xaerominimap", versionRange = "[24.7.1,)", description = "Clears the last rendered entity of `RadarStateUpdater` and `DestinationHandler` on client player clone")
public class UntrackedIssue001 {
    public static final VarHandle RENDER_ENTITY;

    static {
        RENDER_ENTITY = ReflectionHelper.getFieldFromClass(DestinationHandler.class, "renderEntity", Entity.class, false);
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
