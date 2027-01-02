package dev.uncandango.alltheleaks.leaks.client.mods.simplyjetpacks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import tomson124.simplyjetpacks.handlers.CommonJetpackHandler;

import java.lang.invoke.MethodType;

@Issue(modId = "simplyjetpacks", versionRange = "[3.0.0,)", description = "Removes the old client player from the maps of `CommonJetpackHandler` on clone and when leaving")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CommonJetpackHandler.class, "remove",
                MethodType.methodType(void.class, Player.class), true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOnClone);
        gameBus.addListener(this::removeOnLeave);
    }

    private void removeOnClone(ClientPlayerNetworkEvent.Clone event) {
        CommonJetpackHandler.remove(event.getOldPlayer());
    }

    private void removeOnLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        if (event.getPlayer() != null)
            CommonJetpackHandler.remove(event.getPlayer());
    }
}
