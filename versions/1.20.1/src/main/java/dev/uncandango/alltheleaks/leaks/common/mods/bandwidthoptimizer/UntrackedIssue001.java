package dev.uncandango.alltheleaks.leaks.common.mods.bandwidthoptimizer;

import com.PinkCats.bandwidthoptimizer.gate.IdleGateServerState;
import com.PinkCats.bandwidthoptimizer.integration.watut.ServerWatutClientStats;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.ref.WeakReference;

@Issue(modId = "bandwidthoptimizer", versionRange = "[5.10.33.155,)", mixins = "main.IdleGateServerStateMixin", description = "Removes the old player from `ServerWatutClientStats#CLIENTS` on player clone, and the listener for the end of the connection no longer holds its first player", suspects = {
        "com.PinkCats.bandwidthoptimizer.integration.watut.ServerWatutClientStats#CLIENTS",
        "com.PinkCats.bandwidthoptimizer.gate.IdleGateServerState$$Lambda#arg$2" })
public class UntrackedIssue001 {
    public static final MethodHandle CLEAR_CHANNEL_STATE;

    static {
        CLEAR_CHANNEL_STATE = ReflectionHelper.getMethodFromClass(IdleGateServerState.class, "clearChannelState",
                MethodType.methodType(void.class, String.class), true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(ServerWatutClientStats.class, "remove",
                MethodType.methodType(void.class, Object.class), true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::removeOldPlayer);
    }

    private void removeOldPlayer(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer player)
            ServerWatutClientStats.remove(player);
    }

    /** Does the same as the listener of the mod */
    public static GenericFutureListener<Future<Object>> createCloseListener(String channelId, ServerPlayer player) {
        var reference = new WeakReference<>(player);
        return future -> {
            try {
                CLEAR_CHANNEL_STATE.invoke(channelId);
            } catch (Throwable e) {
                throw new IllegalStateException(e);
            }
            var current = reference.get();
            if (current != null)
                ServerWatutClientStats.remove(current);
        };
    }
}
