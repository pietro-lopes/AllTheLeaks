package dev.uncandango.alltheleaks.leaks.common.mods.libx;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import org.moddingx.libx.impl.BlockEntityUpdateQueue;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "libx", versionRange = "[1.20.1-5.0.14,)", description = "Clears `BlockEntityUpdateQueue#updateQueue` on server stop")
public class UntrackedIssue001 {
    public static final VarHandle UPDATE_QUEUE;

    static {
        UPDATE_QUEUE = ReflectionHelper.getFieldFromClass(BlockEntityUpdateQueue.class, "updateQueue", Map.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearQueue);
    }

    private void clearQueue(ServerStoppedEvent event) {
        ((Map<?, ?>) UPDATE_QUEUE.get()).clear();
    }
}
