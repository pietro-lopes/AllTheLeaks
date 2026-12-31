package dev.uncandango.alltheleaks.leaks.client.mods.pocket;

import com.misterblusky9.pocket.compression.EntityCompressionTargeting;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "pocket", versionRange = "[0.40.3,)", description = "Clears `EntityCompressionTargeting#cachedLevel`, `cachedPlayer` and `cachedTargets` when the client level or player changes")
public class UntrackedIssue001 {
    public static final VarHandle CACHED_LEVEL;
    public static final VarHandle CACHED_PLAYER;
    public static final VarHandle CACHED_TARGETS;

    static {
        CACHED_LEVEL = ReflectionHelper.getFieldFromClass(EntityCompressionTargeting.class, "cachedLevel", Level.class,
                true);
        CACHED_PLAYER = ReflectionHelper.getFieldFromClass(EntityCompressionTargeting.class, "cachedPlayer",
                Player.class, true);
        CACHED_TARGETS = ReflectionHelper.getFieldFromClass(EntityCompressionTargeting.class, "cachedTargets",
                Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clear();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clear();
    }

    // Only valid for one tick, the client is the only one that uses it
    private static void clear() {
        CACHED_LEVEL.set((Level) null);
        CACHED_PLAYER.set((Player) null);
        ((Map<?, ?>) CACHED_TARGETS.get()).clear();
    }
}
