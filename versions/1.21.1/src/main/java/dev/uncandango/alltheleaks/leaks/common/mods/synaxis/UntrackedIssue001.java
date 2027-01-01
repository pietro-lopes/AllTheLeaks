package dev.uncandango.alltheleaks.leaks.common.mods.synaxis;

import com.verr1.synaxis.foundation.physics.PhysicsBodyLookup;
import com.verr1.synaxis.foundation.physics.SynaxisPhysics;
import com.verr1.synaxis.foundation.physics.sable.SablePhysicsBackend;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.concurrent.ConcurrentMap;

@Issue(modId = "synaxis", versionRange = "[1.4.3,)", description = "Removes the level from `SablePhysicsBackend#pendingReadyContainers` when it unloads")
public class UntrackedIssue001 {
    public static final VarHandle BODY_LOOKUP;
    public static final VarHandle PENDING_READY_CONTAINERS;

    static {
        // runtime integrity check
        BODY_LOOKUP = ReflectionHelper.getFieldFromClass(SynaxisPhysics.class, "bodyLookup", PhysicsBodyLookup.class,
                true);
        PENDING_READY_CONTAINERS = ReflectionHelper.getFieldFromClass(SablePhysicsBackend.class,
                "pendingReadyContainers", ConcurrentMap.class, false);
        ReflectionHelper.getMethodFromClass(ServerSubLevelContainer.class, "getLevel",
                MethodType.methodType(ServerLevel.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeLevel);
    }

    // The mod takes a level out at its first physics tick, but the fake levels of other mods never tick
    private void removeLevel(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level && BODY_LOOKUP.get() instanceof SablePhysicsBackend backend) {
            var pending = (ConcurrentMap<?, ?>) PENDING_READY_CONTAINERS.get(backend);
            pending.values().removeIf(
                    container -> container instanceof ServerSubLevelContainer server && server.getLevel() == level);
        }
    }
}
