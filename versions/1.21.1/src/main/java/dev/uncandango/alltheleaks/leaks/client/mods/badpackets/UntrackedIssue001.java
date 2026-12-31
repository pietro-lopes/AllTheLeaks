package dev.uncandango.alltheleaks.leaks.client.mods.badpackets;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import lol.bai.badpackets.impl.handler.ClientPlayPacketHandler;
import net.minecraft.client.multiplayer.ClientPacketListener;

import java.lang.invoke.MethodType;

@Issue(modId = "badpackets", versionRange = "[0.8.1]", description = "Removes the client packet handler from `ChannelRegistry#handlers` when the packet listener closes", mixins = "main.ClientPacketListenerMixin")
public class UntrackedIssue001 {

    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(ClientPlayPacketHandler.Holder.class, "badpackets_getHandler",
                MethodType.methodType(ClientPlayPacketHandler.class), false);
        ReflectionHelper.getMethodFromClass(ClientPlayPacketHandler.class, "remove",
                MethodType.methodType(void.class), false);
    }

    public static void clearPacketsFromHandler(ClientPacketListener listener) {
        try {
            if (listener instanceof ClientPlayPacketHandler.Holder holder) {
                holder.badpackets_getHandler().remove();
            }
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Error while trying to clear packets from handler", e);
        }
    }
}
