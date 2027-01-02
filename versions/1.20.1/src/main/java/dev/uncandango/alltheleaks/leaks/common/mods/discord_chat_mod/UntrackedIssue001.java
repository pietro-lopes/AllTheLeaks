package dev.uncandango.alltheleaks.leaks.common.mods.discord_chat_mod;

import com.denisnumb.discord_chat_mod.DiscordChatMod;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "discord_chat_mod", versionRange = "[2.5.4,2.9.0)", description = "Clears `DiscordChatMod#server` when the server stops")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(DiscordChatMod.class, "server", MinecraftServer.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(EventPriority.LOWEST, this::clearServer);
    }

    // After the mod, which sends its last message in the same event
    private void clearServer(ServerStoppedEvent event) {
        DiscordChatMod.server = null;
    }
}
