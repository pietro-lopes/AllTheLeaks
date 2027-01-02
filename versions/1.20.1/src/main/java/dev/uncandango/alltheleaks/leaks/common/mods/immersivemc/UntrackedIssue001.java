package dev.uncandango.alltheleaks.leaks.common.mods.immersivemc;

import com.hammy275.immersivemc.server.ServerSubscriber;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "immersivemc", versionRange = "[1.5.0-beta2,)", description = "Clears `ServerSubscriber#server` when the server stops")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ServerSubscriber.class, "server", MinecraftServer.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearServer);
    }

    private void clearServer(ServerStoppedEvent event) {
        ServerSubscriber.server = null;
    }
}
