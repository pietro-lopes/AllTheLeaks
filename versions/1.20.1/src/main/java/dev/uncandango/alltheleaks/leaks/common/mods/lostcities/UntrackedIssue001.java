package dev.uncandango.alltheleaks.leaks.common.mods.lostcities;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;

import java.lang.invoke.VarHandle;

@Issue(modId = "lostcities", versionRange = "[1.20-7.5.9,)", mixins = "main.ChunkDriverMixin", description = "Clears `ChunkDriver#cache` after each chunk, the worker threads keep the driver. DCSharp adds the level to the cache")
public class UntrackedIssue001 {
    private static final VarHandle CACHE = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("mcjty.lostcities.worldgen.ChunkDriver"), "cache",
            ReflectionHelper.getClass("mcjty.lostcities.worldgen.ChunkDriver$SectionCache"), false);

    public static void clearCache(Object driver) {
        CACHE.set(driver, (Object) null);
    }
}
