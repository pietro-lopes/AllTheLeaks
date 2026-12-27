package dev.uncandango.alltheleaks.leaks.client.mods.enigmaticlegacy;

import com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler;
import com.aizistral.enigmaticlegacy.objects.CooldownMap;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodType;

@Issue(modId = "enigmaticlegacy", versionRange = "[2.30.1,)", description = "Updates the player at `EnigmaticEventHandler#DEFERRED_TOASTS` on client clone and removes it on logout")
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLogout);
    }

    static {
        var dummy = EnigmaticEventHandler.DEFERRED_TOASTS;
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CooldownMap.class, "put",
                MethodType.methodType(Object.class, Object.class, Object.class), false);
        ReflectionHelper.getMethodFromClass(CooldownMap.class, "remove",
                MethodType.methodType(Object.class, Object.class), false);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        EnigmaticEventHandler.DEFERRED_TOASTS.put(event.getNewPlayer(),
                EnigmaticEventHandler.DEFERRED_TOASTS.remove(event.getOldPlayer()));
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        EnigmaticEventHandler.DEFERRED_TOASTS.remove(event.getPlayer());
    }
}
