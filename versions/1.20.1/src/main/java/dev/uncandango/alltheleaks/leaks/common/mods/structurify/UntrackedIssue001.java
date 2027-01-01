package dev.uncandango.alltheleaks.leaks.common.mods.structurify;

import dev.uncandango.alltheleaks.annotation.Issue;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "structurify", versionRange = "[2.0.29,)", mixins = "main.ChunkGeneratorHeightCacheMixin", suspects = "com.faboslav.structurify.common.world.level.chunk.ChunkGeneratorHeightCacheKey#heightAccessor", description = "Clears the height caches of the worker threads when the server stops")
public class UntrackedIssue001 {
    private static final List<WeakReference<Map<?, ?>>> CACHES = new ArrayList<>();

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearCaches);
    }

    public static void track(Map<?, ?> cache) {
        synchronized (CACHES) {
            CACHES.removeIf(reference -> reference.refersTo(null));
            CACHES.add(new WeakReference<>(cache));
        }
    }

    private void clearCaches(ServerStoppedEvent event) {
        synchronized (CACHES) {
            for (var reference : CACHES) {
                var cache = reference.get();
                if (cache != null)
                    cache.clear();
            }
        }
    }
}
