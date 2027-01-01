package dev.uncandango.alltheleaks.leaks.common.mods.lithostitched;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.lang.invoke.VarHandle;

@Issue(modId = "lithostitched", versionRange = "[1.0.0,)", description = "Clears the mixin added field `ServerLifecycleHooks#serverInstance` when the server has stopped")
public class UntrackedIssue001 {
    private static final VarHandle SERVER_INSTANCE;

    static {
        SERVER_INSTANCE = ReflectionHelper.getFieldFromClass(ServerLifecycleHooks.class, "serverInstance",
                MinecraftServer.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnStop);
    }

    // It is only used while a server starts, which sets it again
    private void clearOnStop(ServerStoppedEvent event) {
        SERVER_INSTANCE.set((Object) null);
    }
}
