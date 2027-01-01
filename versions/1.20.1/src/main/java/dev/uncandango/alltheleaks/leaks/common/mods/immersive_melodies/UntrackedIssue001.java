package dev.uncandango.alltheleaks.leaks.common.mods.immersive_melodies;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "immersive_melodies", versionRange = "[0.0.1,0.8.4)", suspects = {
        "immersive_melodies.resources.ServerMelodyManager#server" }, description = "Clears `ServerMelodyManager#server` when the server has stopped, like newer versions of the mod do")
public class UntrackedIssue001 {
    private static final VarHandle SERVER;

    static {
        SERVER = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("immersive_melodies.resources.ServerMelodyManager"), "server",
                MinecraftServer.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnStop);
    }

    private void clearOnStop(ServerStoppedEvent event) {
        SERVER.set((Object) null);
    }
}
