package dev.uncandango.alltheleaks.leaks.common.mods.geneticsresequenced;

import dev.aaronhowser.mods.geneticsresequenced.util.InventoryListener;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.MethodType;

@Issue(modId = "geneticsresequenced", versionRange = "[1.1.10,1.5.1]", description = "Stops the `InventoryListener` of the old player on clone and starts one for the new player on respawn")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(InventoryListener.Companion.class, "startListening",
                MethodType.methodType(void.class, ServerPlayer.class), false);
        ReflectionHelper.getMethodFromClass(InventoryListener.Companion.class, "stopListening",
                MethodType.methodType(void.class, ServerPlayer.class), false);
        ReflectionHelper.getFieldFromClass(InventoryListener.class, "Companion", InventoryListener.Companion.class,
                true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updateListenerOnClone);
        gameBus.addListener(this::updateListenerRespawn);
    }

    private void updateListenerOnClone(PlayerEvent.Clone event) {
        InventoryListener.Companion.stopListening((ServerPlayer) event.getOriginal());
    }

    private void updateListenerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        InventoryListener.Companion.startListening((ServerPlayer) event.getEntity());
    }
}
