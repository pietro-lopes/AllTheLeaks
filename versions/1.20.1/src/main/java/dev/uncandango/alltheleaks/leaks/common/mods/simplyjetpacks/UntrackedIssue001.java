package dev.uncandango.alltheleaks.leaks.common.mods.simplyjetpacks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import tomson124.simplyjetpacks.handlers.CommonJetpackHandler;

import java.lang.invoke.MethodType;

@Issue(modId = "simplyjetpacks", versionRange = "[1.20.1-2.10.0.0,)", description = "Removes the old player from the maps of `CommonJetpackHandler` after a respawn, the mod only does that on logout and dimension change", suspects = {
        "tomson124.simplyjetpacks.handlers.CommonJetpackHandler#INVERTED",
        "tomson124.simplyjetpacks.handlers.CommonJetpackHandler#HOLDING_UP",
        "tomson124.simplyjetpacks.handlers.CommonJetpackHandler#HOLDING_DOWN",
        "tomson124.simplyjetpacks.handlers.CommonJetpackHandler#HOLDING_FORWARDS",
        "tomson124.simplyjetpacks.handlers.CommonJetpackHandler#HOLDING_BACKWARDS",
        "tomson124.simplyjetpacks.handlers.CommonJetpackHandler#HOLDING_LEFT",
        "tomson124.simplyjetpacks.handlers.CommonJetpackHandler#HOLDING_RIGHT" })
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CommonJetpackHandler.class, "remove",
                MethodType.methodType(void.class, Player.class), true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::removeOldPlayer);
    }

    private void removeOldPlayer(PlayerEvent.Clone event) {
        CommonJetpackHandler.remove(event.getOriginal());
    }
}
