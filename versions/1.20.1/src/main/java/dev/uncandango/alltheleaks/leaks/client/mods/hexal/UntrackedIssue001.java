package dev.uncandango.alltheleaks.leaks.client.mods.hexal;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import ram.talia.hexal.api.linkable.PlayerLinkstore;
import ram.talia.hexal.forge.eventhandlers.PlayerLinkstoreEventHandler;

import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.UUID;

@Issue(modId = "hexal", versionRange = "[0.3.0,)", description = "Renews the player in `PlayerLinkstoreEventHandler#renderCentres` on client player clone, the server sends the links again", suspects = {
        "ram.talia.hexal.forge.eventhandlers.PlayerLinkstoreEventHandler#renderCentres",
        "ram.talia.hexal.api.linkable.PlayerLinkstore$RenderCentre#player" })
public class UntrackedIssue001 {
    public static final VarHandle RENDER_CENTRES;

    static {
        RENDER_CENTRES = ReflectionHelper.getFieldFromClass(PlayerLinkstoreEventHandler.class, "renderCentres",
                Map.class, true);
        // runtime integrity check
        ReflectionHelper.getConstructorFromClass(PlayerLinkstore.RenderCentre.class, Player.class);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::renewPlayer);
    }

    @SuppressWarnings("unchecked")
    private void renewPlayer(ClientPlayerNetworkEvent.Clone event) {
        var player = event.getNewPlayer();
        ((Map<UUID, PlayerLinkstore.RenderCentre>) RENDER_CENTRES.get()).replace(player.getUUID(),
                new PlayerLinkstore.RenderCentre(player));
    }
}
