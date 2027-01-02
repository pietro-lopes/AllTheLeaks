package dev.uncandango.alltheleaks.leaks.client.mods.simplyjetpacks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import tomson124.simplyjetpacks.handlers.CommonJetpackHandler;

import java.lang.invoke.MethodType;

@Issue(modId = "simplyjetpacks", versionRange = "[1.20.1-2.10.0.0,)", description = "Removes the old client player from the maps of `CommonJetpackHandler` on clone and when leaving")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CommonJetpackHandler.class, "remove",
                MethodType.methodType(void.class, Player.class), true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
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
