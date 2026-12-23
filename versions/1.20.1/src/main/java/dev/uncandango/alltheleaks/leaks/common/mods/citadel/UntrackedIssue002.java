package dev.uncandango.alltheleaks.leaks.common.mods.citadel;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "citadel", versionRange = "[2.6.2,)", description = "Clears `ServerProxy#minecraftServer` on server stopped")
public class UntrackedIssue002 {
    public static final VarHandle MINECRAFT_SERVER;

    static {
        MINECRAFT_SERVER = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.github.alexthe666.citadel.ServerProxy"), "minecraftServer",
                MinecraftServer.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearServer);
    }

    private void clearServer(ServerStoppedEvent event) {
        if (MINECRAFT_SERVER.get() == event.getServer()) {
            MINECRAFT_SERVER.set((MinecraftServer) null);
        }
    }
}
