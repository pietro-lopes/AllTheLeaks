package dev.uncandango.alltheleaks.leaks.common.mods.cold_sweat;

import com.momosoftworks.coldsweat.common.capability.SidedCapabilityCache;
import com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager;
import com.momosoftworks.coldsweat.common.capability.handler.ShearableFurManager;
import com.momosoftworks.coldsweat.util.entity.EntityHelper;
import com.momosoftworks.coldsweat.util.math.MappedCache;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.function.Predicate;

@Issue(modId = "cold_sweat", versionRange = "[2.4.5,2.5-b01a)", description = "Clears the entities of the server from the caches of Cold Sweat when it stops, they only drop removed entities", suspects = {
        "com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager#CAP_CACHE",
        "com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager#TEMP_MODIFIER_IMMUNITIES",
        "com.momosoftworks.coldsweat.common.capability.handler.ShearableFurManager#CAP_CACHE" })
public class UntrackedIssue001 {
    public static final VarHandle ENTITY_DATA_CACHE;

    static {
        ENTITY_DATA_CACHE = ReflectionHelper.getFieldFromClass(EntityHelper.class, "ENTITY_DATA_CACHE",
                MappedCache.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(SidedCapabilityCache.class, "clearServer",
                MethodType.methodType(void.class), false);
        ReflectionHelper.getFieldFromClass(EntityTempManager.class, "CAP_CACHE", SidedCapabilityCache.class, true);
        ReflectionHelper.getFieldFromClass(EntityTempManager.class, "TEMP_MODIFIER_IMMUNITIES", MappedCache.class,
                true);
        ReflectionHelper.getFieldFromClass(ShearableFurManager.class, "CAP_CACHE", SidedCapabilityCache.class, true);
        ReflectionHelper.getMethodFromClass(MappedCache.class, "removeIf",
                MethodType.methodType(void.class, Predicate.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearServerEntities);
    }

    /** The client and the server share these */
    @SuppressWarnings("unchecked")
    public static void removeFromSharedCaches(Predicate<Entity> predicate) {
        EntityTempManager.TEMP_MODIFIER_IMMUNITIES.removeIf(predicate);
        ((MappedCache<Entity, ?>) ENTITY_DATA_CACHE.get()).removeIf(predicate);
    }

    private void clearServerEntities(ServerStoppedEvent event) {
        EntityTempManager.CAP_CACHE.clearServer();
        ShearableFurManager.CAP_CACHE.clearServer();
        removeFromSharedCaches(entity -> !entity.level().isClientSide());
    }
}
