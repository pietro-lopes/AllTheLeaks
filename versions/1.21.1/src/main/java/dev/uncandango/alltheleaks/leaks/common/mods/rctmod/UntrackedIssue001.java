package dev.uncandango.alltheleaks.leaks.common.mods.rctmod;

import com.gitlab.srcmc.rctmod.api.RCTMod;
import com.gitlab.srcmc.rctmod.api.data.save.TrainerPlayerData;
import com.gitlab.srcmc.rctmod.api.data.sync.PlayerState;
import com.gitlab.srcmc.rctmod.api.service.TrainerManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "rctmod", versionRange = "[0.19.2-beta,)", description = "Removes players that left from `PlayerState#remoteStates` and `TrainerPlayerData#player`, and updates `PlayerState#player` after a respawn")
public class UntrackedIssue001 {
    public static final VarHandle REMOTE_STATES;
    public static final VarHandle PLAYER;

    static {
        REMOTE_STATES = ReflectionHelper.getFieldFromClass(PlayerState.class, "remoteStates", Map.class, true);
        PLAYER = ReflectionHelper.getFieldFromClass(PlayerState.class, "player", Player.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(RCTMod.class, "getInstance",
                MethodType.methodType(RCTMod.class), true);
        ReflectionHelper.getMethodFromClass(RCTMod.class, "getTrainerManager",
                MethodType.methodType(TrainerManager.class), false);
        ReflectionHelper.getMethodFromClass(TrainerPlayerData.class, "forPlayer",
                MethodType.methodType(TrainerPlayerData.class, Player.class), false);
        ReflectionHelper.getMethodFromClass(TrainerManager.class, "getData",
                MethodType.methodType(TrainerPlayerData.class, Player.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        // After the mod itself, which still uses them
        gameBus.addListener(EventPriority.LOWEST, this::removePlayer);
        gameBus.addListener(this::updatePlayer);
        gameBus.addListener(this::clear);
    }

    private void removePlayer(PlayerEvent.PlayerLoggedOutEvent event) {
        var player = event.getEntity();
        if (((Map<?, ?>) REMOTE_STATES.get()).remove(player.getUUID()) == null)
            return;
        // The world keeps this data, and the mod sets the player every time it gets it
        RCTMod.getInstance().getTrainerManager().getData(player).forPlayer(null);
    }

    // It is only set when the player joins
    private void updatePlayer(PlayerEvent.Clone event) {
        var state = (PlayerState) ((Map<?, ?>) REMOTE_STATES.get()).get(event.getEntity().getUUID());
        if (state != null)
            PLAYER.set(state, (Player) event.getEntity());
    }

    private void clear(ServerStoppedEvent event) {
        ((Map<?, ?>) REMOTE_STATES.get()).clear();
    }
}
