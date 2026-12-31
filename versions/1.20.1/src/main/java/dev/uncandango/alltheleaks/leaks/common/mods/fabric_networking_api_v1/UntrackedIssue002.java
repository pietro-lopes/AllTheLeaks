package dev.uncandango.alltheleaks.leaks.common.mods.fabric_networking_api_v1;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.fabricmc.fabric.impl.networking.AbstractNetworkAddon;
import net.fabricmc.fabric.impl.networking.GlobalReceiverRegistry;
import net.fabricmc.fabric.impl.networking.server.ServerNetworkingImpl;
import net.fabricmc.fabric.impl.networking.server.ServerPlayNetworkAddon;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Set;

@Issue(modId = "fabric_networking_api_v1", versionRange = "[1.3.11,)", description = "Ends the sessions of a stopped server in `ServerNetworkingImpl#PLAY`. Fake players with their own connection, such as those of Steam 'n' Rails, never disconnect")
public class UntrackedIssue002 {
    private static final VarHandle TRACKED_ADDONS = ReflectionHelper.getFieldFromClass(GlobalReceiverRegistry.class,
            "trackedAddons", Set.class, false);
    private static final VarHandle SERVER = ReflectionHelper.getFieldFromClass(ServerPlayNetworkAddon.class, "server",
            MinecraftServer.class, false);

    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(GlobalReceiverRegistry.class, "endSession",
                MethodType.methodType(void.class, AbstractNetworkAddon.class), false);
        ReflectionHelper.getFieldFromClass(ServerNetworkingImpl.class, "PLAY", GlobalReceiverRegistry.class, true);
    }

    public UntrackedIssue002() {
        MinecraftForge.EVENT_BUS.addListener(this::endSessions);
    }

    private void endSessions(ServerStoppedEvent event) {
        var registry = ServerNetworkingImpl.PLAY;
        for (var addon : List.copyOf((Set<?>) TRACKED_ADDONS.get(registry))) {
            if (addon instanceof ServerPlayNetworkAddon playAddon
                    && (MinecraftServer) SERVER.get(playAddon) == event.getServer())
                registry.endSession(playAddon);
        }
    }
}
