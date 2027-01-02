package dev.uncandango.alltheleaks.leaks.client.mods.discord_chat_mod;

import com.denisnumb.discord_chat_mod.DiscordChatMod;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

@Issue(modId = "discord_chat_mod", versionRange = "[2.9.0,)", description = "Clears `DiscordChatMod#server` after the server stopped and the mod is done connecting to Discord")
public class UntrackedIssue001 {
    private static final AtomicBoolean CONNECTING;

    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(DiscordChatMod.class, "server", MinecraftServer.class, true);
        CONNECTING = (AtomicBoolean) ReflectionHelper.getFieldFromClass(DiscordChatMod.class, "discordConnecting",
                AtomicBoolean.class, true).get();
    }

    private volatile WeakReference<MinecraftServer> stopped = new WeakReference<>(null);

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(EventPriority.LOWEST, this::rememberServer);
        gameBus.addListener(this::clearServer);
    }

    // After the mod, which sends its last message in the same event
    private void rememberServer(ServerStoppedEvent event) {
        stopped = new WeakReference<>(event.getServer());
    }

    // When the world was left while the mod was still connecting, it asks the server if it has to disconnect again
    private void clearServer(TickEvent.ClientTickEvent event) {
        var server = stopped.get();
        if (server == null || CONNECTING.get())
            return;
        if (DiscordChatMod.server == server)
            DiscordChatMod.server = null;
        stopped.clear();
    }
}
