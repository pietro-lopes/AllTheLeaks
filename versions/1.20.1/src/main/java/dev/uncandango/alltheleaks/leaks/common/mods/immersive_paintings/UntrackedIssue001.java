package dev.uncandango.alltheleaks.leaks.common.mods.immersive_paintings;

import immersive_paintings.resources.ServerPaintingManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "immersive_paintings", versionRange = "[0.6.1,)", description = "Clears `ServerPaintingManager#server` when the server stops")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ServerPaintingManager.class, "server", MinecraftServer.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearServer);
    }

    private void clearServer(ServerStoppedEvent event) {
        ServerPaintingManager.server = null;
    }
}
