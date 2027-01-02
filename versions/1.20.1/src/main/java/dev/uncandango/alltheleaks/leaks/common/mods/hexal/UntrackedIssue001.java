package dev.uncandango.alltheleaks.leaks.common.mods.hexal;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import ram.talia.hexal.api.linkable.PlayerLinkstore;
import ram.talia.hexal.forge.eventhandlers.PlayerLinkstoreEventHandler;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.UUID;

@Issue(modId = "hexal", versionRange = "[0.3.0,)", description = "Moves the links in `PlayerLinkstoreEventHandler#linkstores` to the new player after a respawn", suspects = {
        "ram.talia.hexal.forge.eventhandlers.PlayerLinkstoreEventHandler#linkstores",
        "ram.talia.hexal.api.linkable.PlayerLinkstore#player" })
public class UntrackedIssue001 {
    public static final VarHandle LINKSTORES;

    static {
        LINKSTORES = ReflectionHelper.getFieldFromClass(PlayerLinkstoreEventHandler.class, "linkstores", Map.class,
                true);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(PlayerLinkstore.class, "player", ServerPlayer.class, false);
        ReflectionHelper.getMethodFromClass(PlayerLinkstore.class, "getPlayer",
                MethodType.methodType(ServerPlayer.class), false);
        ReflectionHelper.getConstructorFromClass(PlayerLinkstore.class, ServerPlayer.class);
        ReflectionHelper.getMethodFromClass(PlayerLinkstore.class, "saveAdditionalData",
                MethodType.methodType(void.class, CompoundTag.class), false);
        ReflectionHelper.getMethodFromClass(PlayerLinkstore.class, "loadAdditionalData",
                MethodType.methodType(void.class, CompoundTag.class), false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::moveLinks);
    }

    // The mod saves the links only when the player leaves, so removing the old ones would lose them
    @SuppressWarnings("unchecked")
    private void moveLinks(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player))
            return;
        ((Map<UUID, PlayerLinkstore>) LINKSTORES.get()).computeIfPresent(player.getUUID(), (id, old) -> {
            if (old.getPlayer() == player)
                return old;
            var tag = new CompoundTag();
            old.saveAdditionalData(tag);
            var links = new PlayerLinkstore(player);
            links.loadAdditionalData(tag);
            return links;
        });
    }
}
