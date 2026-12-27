package dev.uncandango.alltheleaks.leaks.common.mods.railways;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "railways", versionRange = "[1.7.4,)", description = "Clears the listener of `ConductorFakePlayerForge#NETWORK_MANAGER` when the server stops")
public class UntrackedIssue001 {
    private static final VarHandle NETWORK_MANAGER = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.railwayteam.railways.forge.ConductorFakePlayerForge"), "NETWORK_MANAGER",
            Connection.class, true);
    private static final VarHandle PACKET_LISTENER = ReflectionHelper.getFieldFromClass(Connection.class,
            ReflectionHelper.SRG_NAMES ? "f_129470_" : "packetListener", PacketListener.class, false);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearListener);
    }

    private void clearListener(ServerStoppedEvent event) {
        PACKET_LISTENER.set((Connection) NETWORK_MANAGER.get(), (PacketListener) null);
    }
}
