package dev.uncandango.alltheleaks.leaks.client.mods.eclipticseasons_voxycompact;

import com.teamtea.eclipticseasons_voxycompact.compat.voxy.client.VoxyGeometryRefreshManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "eclipticseasons_voxycompact", versionRange = "[0.2.14-alpha-v3-2,)", description = "Clears `VoxyGeometryRefreshManager#INSTANCES` when the client level unloads. A renderer of Voxy that failed to start is never removed")
public class UntrackedIssue001 {
    public static final VarHandle INSTANCES;

    static {
        INSTANCES = ReflectionHelper.getFieldFromClass(VoxyGeometryRefreshManager.class, "INSTANCES", Set.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnLevelUnload);
    }

    // Voxy stops its renderer right after this and makes a new one for the next level
    private void clearOnLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide())
            ((Set<?>) INSTANCES.get()).clear();
    }
}
