package dev.uncandango.alltheleaks.leaks.client.mods.betterf3;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import me.cominixo.betterf3.modules.BaseModule;
import me.cominixo.betterf3.modules.LocationModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Issue(modId = "betterf3", versionRange = "[11.0.3,)", description = "Clears `LocationModule#chunkFuture` when the player is in another chunk or level, the mod keeps the first server chunk forever")
public class UntrackedIssue001 {
    public static final VarHandle CHUNK_FUTURE;

    static {
        CHUNK_FUTURE = ReflectionHelper.getFieldFromClass(LocationModule.class, "chunkFuture", CompletableFuture.class,
                false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(BaseModule.class, "allModules", List.class, true);
    }

    private long lastChunk = ChunkPos.INVALID_CHUNK_POS;

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnMove);
        gameBus.addListener(this::clearOnLevelChange);
    }

    // The same as the debug screen of Minecraft
    private void clearOnMove(ClientTickEvent.Post event) {
        var player = Minecraft.getInstance().player;
        var chunk = player == null ? ChunkPos.INVALID_CHUNK_POS : player.chunkPosition().toLong();
        if (chunk == lastChunk)
            return;
        lastChunk = chunk;
        clear();
    }

    private void clearOnLevelChange(UpdateableLevel.RenderEnginesUpdated event) {
        clear();
    }

    private static void clear() {
        for (var module : BaseModule.allModules) {
            if (module instanceof LocationModule)
                CHUNK_FUTURE.set(module, (CompletableFuture<?>) null);
        }
    }
}
