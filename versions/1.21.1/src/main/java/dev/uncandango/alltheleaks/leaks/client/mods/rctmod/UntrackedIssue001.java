package dev.uncandango.alltheleaks.leaks.client.mods.rctmod;

import com.gitlab.srcmc.rctmod.api.data.sync.PlayerState;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "rctmod", versionRange = "[0.19.2-beta,)", description = "Updates `PlayerState#player` of the local player after a respawn or dimension change")
public class UntrackedIssue001 {
    public static final VarHandle LOCAL_STATE;
    public static final VarHandle PLAYER;

    static {
        LOCAL_STATE = ReflectionHelper.getFieldFromClass(PlayerState.class, "localState", PlayerState.class, true);
        PLAYER = ReflectionHelper.getFieldFromClass(PlayerState.class, "player", Player.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updatePlayer);
    }

    // It is only set when the player joins
    private void updatePlayer(ClientPlayerNetworkEvent.Clone event) {
        var state = (PlayerState) LOCAL_STATE.get();
        if (state != null)
            PLAYER.set(state, (Player) event.getNewPlayer());
    }
}
