package dev.uncandango.alltheleaks.leaks.common.mods.forge;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.accessor.ConnectionAccessor;
import dev.uncandango.alltheleaks.mixin.core.accessor.FakePlayerNetHandlerAccessor;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "forge", versionRange = "[47.2,)", mixins = { "accessor.FakePlayerNetHandlerAccessor",
        "accessor.ConnectionAccessor" }, description = "Clears the packet listener of `FakePlayerNetHandler#DUMMY_CONNECTION` on server stopped, and when the level of its fake player unloads")
public class UntrackedIssue002 {
    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearPacketListener);
        gameBus.addListener(this::clearOnLevelUnload);
    }

    private void clearPacketListener(ServerStoppedEvent event) {
        if (FakePlayerNetHandlerAccessor.getDUMMY_CONNECTION() instanceof ConnectionAccessor accessor) {
            accessor.setPacketListener(null);
        }
    }

    // UntrackedIssue001 only knows the fake players that go through PlayerList#getPlayerAdvancements, other mods can
    // replace it
    private void clearOnLevelUnload(LevelEvent.Unload event) {
        var connection = FakePlayerNetHandlerAccessor.getDUMMY_CONNECTION();
        if (connection.getPacketListener() instanceof ServerGamePacketListenerImpl listener && listener.player != null
                && listener.player.level() == event.getLevel() && connection instanceof ConnectionAccessor accessor) {
            accessor.setPacketListener(null);
        }
    }
}
