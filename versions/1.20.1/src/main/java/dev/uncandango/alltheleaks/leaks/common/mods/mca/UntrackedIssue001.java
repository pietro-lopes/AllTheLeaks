package dev.uncandango.alltheleaks.leaks.common.mods.mca;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "mca", versionRange = "[7.5.3,)", suspects = "forge.net.conczin.mca.MCA#server", description = "Clears `MCA#server` when the server has stopped")
public class UntrackedIssue001 {
    private static final VarHandle SERVER;

    static {
        SERVER = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getFirstClass("forge.net.conczin.mca.MCA", "forge.net.mca.MCA"), "server",
                MinecraftServer.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnStop);
    }

    private void clearOnStop(ServerStoppedEvent event) {
        SERVER.set((Object) null);
    }
}
