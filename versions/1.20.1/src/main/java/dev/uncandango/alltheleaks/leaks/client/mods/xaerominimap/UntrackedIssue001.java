package dev.uncandango.alltheleaks.leaks.client.mods.xaerominimap;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import xaero.common.XaeroMinimapSession;
import xaero.common.minimap.waypoints.WaypointsManager;
import xaero.hud.minimap.radar.RadarSession;
import xaero.hud.minimap.radar.state.RadarStateUpdater;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "xaerominimap", versionRange = "*", description = "Clears the last rendered entity of the minimap radar on client player clone")
public class UntrackedIssue001 {
    public static final VarHandle XAERO_MINIMAP_SESSION;

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearLastRenderedEntity);
    }

    static {
        XAERO_MINIMAP_SESSION = ReflectionHelper.getFieldFromClass(ClientPacketListener.class, "xaero_minimapSession",
                XaeroMinimapSession.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(XaeroMinimapSession.class, "getWaypointsManager",
                MethodType.methodType(WaypointsManager.class), false);
        ReflectionHelper.getMethodFromClass(WaypointsManager.class, "getRadarSession",
                MethodType.methodType(RadarSession.class), false);
        ReflectionHelper.getMethodFromClass(RadarSession.class, "getStateUpdater",
                MethodType.methodType(RadarStateUpdater.class), false);
        ReflectionHelper.getMethodFromClass(RadarStateUpdater.class, "setLastRenderViewEntity",
                MethodType.methodType(void.class, Entity.class), false);
    }

    @SuppressWarnings("deprecation")
    private void clearLastRenderedEntity(ClientPlayerNetworkEvent.Clone event) {
        var listener = Minecraft.getInstance().getConnection();
        try {
            var session = (XaeroMinimapSession) XAERO_MINIMAP_SESSION.get(listener);
            session.getWaypointsManager().getRadarSession().getStateUpdater().setLastRenderViewEntity(null);
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Error while trying to clear entity from Xaero Radar", e);
        }
    }
}
