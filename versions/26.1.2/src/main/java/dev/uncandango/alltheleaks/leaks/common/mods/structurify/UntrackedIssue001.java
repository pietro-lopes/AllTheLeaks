package dev.uncandango.alltheleaks.leaks.common.mods.structurify;

import dev.uncandango.alltheleaks.annotation.Issue;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Issue(modId = "structurify", versionRange = "[2.0.43,)", mixins = "main.ChunkGeneratorHeightCacheMixin", description = "Clears the height cache of every thread on server stopped",
        suspects = "com.faboslav.structurify.common.world.level.chunk.ChunkGeneratorHeightCacheKey#heightAccessor")
public class UntrackedIssue001 {
    private static volatile Map<Thread, Object> caches = new ConcurrentHashMap<>();

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearCaches);
    }

    // The keys have the chunk that asked for the height, and the worldgen threads outlive the server.
    // A thread can't clear the ThreadLocal of another one, so the caches are kept here instead
    public static Object getCache(Supplier<?> factory) {
        var current = caches;
        var cache = current.get(Thread.currentThread());
        return cache != null ? cache : current.computeIfAbsent(Thread.currentThread(), thread -> factory.get());
    }

    private void clearCaches(ServerStoppedEvent event) {
        caches = new ConcurrentHashMap<>();
    }
}
