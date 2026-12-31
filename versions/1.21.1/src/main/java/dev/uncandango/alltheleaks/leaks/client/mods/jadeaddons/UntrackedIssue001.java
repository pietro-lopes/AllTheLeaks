package dev.uncandango.alltheleaks.leaks.client.mods.jadeaddons;

import com.google.common.cache.Cache;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import snownee.jade.addon.create.ContraptionExactBlockProvider;

import java.lang.invoke.VarHandle;

@Issue(modId = "jadeaddons", versionRange = "[6.1.2,)", extraModDep = "create", extraModDepVersions = "[0,)", description = "Clears `ContraptionExactBlockProvider#accessorCache` when the client level or the player changes")
public class UntrackedIssue001 {
    public static final VarHandle ACCESSOR_CACHE;

    static {
        ACCESSOR_CACHE = ReflectionHelper.getFieldFromClass(ContraptionExactBlockProvider.class, "accessorCache",
                Cache.class, false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ContraptionExactBlockProvider.class, "INSTANCE",
                ContraptionExactBlockProvider.class, true);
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

    // Its entries only expire when the cache is used again. The clean up is for the keys that were already collected,
    // they keep their accessor until then
    private static void clear() {
        var cache = (Cache<?, ?>) ACCESSOR_CACHE.get(ContraptionExactBlockProvider.INSTANCE);
        cache.invalidateAll();
        cache.cleanUp();
    }
}
