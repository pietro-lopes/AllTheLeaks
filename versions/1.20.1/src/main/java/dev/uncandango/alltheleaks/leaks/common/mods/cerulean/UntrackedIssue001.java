package dev.uncandango.alltheleaks.leaks.common.mods.cerulean;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "cerulean", versionRange = "[2.0.0,)", description = "Clears `StackSizeThresholdManager#collectedFor` when the server stops")
public class UntrackedIssue001 {
    private static final VarHandle COLLECTED_FOR = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("toni.cerulean.impl.StackSizeThresholdManager"), "collectedFor",
            MinecraftServer.class, true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearServer);
    }

    // The thresholds are collected again for the next server
    private void clearServer(ServerStoppedEvent event) {
        COLLECTED_FOR.set((MinecraftServer) null);
    }
}
