package dev.uncandango.alltheleaks.leaks.common.mods.konfig;

import com.iamkaf.konfig.impl.v1.sync.KonfigSync;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "konfig", versionRange = "[0.10.0,)", description = "Replaces the old player in `KonfigSync#players` and `KonfigSync#remotePeers` after a respawn")
public class UntrackedIssue001 {
    public static final VarHandle PLAYERS;
    public static final VarHandle REMOTE_PEERS;

    static {
        PLAYERS = ReflectionHelper.getFieldFromClass(KonfigSync.class, "players", Set.class, true);
        REMOTE_PEERS = ReflectionHelper.getFieldFromClass(KonfigSync.class, "remotePeers", Set.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::replacePlayer);
    }

    private void replacePlayer(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            replace(PLAYERS, player);
            replace(REMOTE_PEERS, player);
        }
    }

    // Both players have the same id, so they are equal. Not on clone, the new one has another id until then.
    @SuppressWarnings("unchecked")
    private static void replace(VarHandle field, ServerPlayer player) {
        var players = (Set<ServerPlayer>) field.get();
        if (players.remove(player))
            players.add(player);
    }
}
