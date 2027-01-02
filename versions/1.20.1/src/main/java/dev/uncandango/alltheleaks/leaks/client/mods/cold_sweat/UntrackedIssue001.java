package dev.uncandango.alltheleaks.leaks.client.mods.cold_sweat;

import com.momosoftworks.coldsweat.common.capability.CapabilityCache;
import com.momosoftworks.coldsweat.common.capability.SidedCapabilityCache;
import com.momosoftworks.coldsweat.common.capability.handler.EntityTempManager;
import com.momosoftworks.coldsweat.common.capability.handler.ShearableFurManager;
import com.momosoftworks.coldsweat.util.math.MappedCache;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.function.Predicate;

@Issue(modId = "cold_sweat", versionRange = "[2.4.1,2.5-b01a)", description = "Clears the entities of old client levels from the caches of Cold Sweat, they only drop removed entities")
public class UntrackedIssue001 {
    public static final VarHandle CLIENT_CACHE;

    static {
        CLIENT_CACHE = ReflectionHelper.getFieldFromClass(SidedCapabilityCache.class, "clientCache",
                CapabilityCache.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CapabilityCache.class, "removeIf",
                MethodType.methodType(void.class, Predicate.class), false);
        ReflectionHelper.getFieldFromClass(EntityTempManager.class, "CAP_CACHE", SidedCapabilityCache.class, true);
        ReflectionHelper.getFieldFromClass(EntityTempManager.class, "TEMP_MODIFIER_IMMUNITIES", MappedCache.class,
                true);
        ReflectionHelper.getFieldFromClass(ShearableFurManager.class, "CAP_CACHE", SidedCapabilityCache.class, true);
        ReflectionHelper.getMethodFromClass(MappedCache.class, "remove",
                MethodType.methodType(void.class, Object.class), false);
        // Skips this one too when the common one does not support the installed version
        ReflectionHelper
                .getClass(dev.uncandango.alltheleaks.leaks.common.mods.cold_sweat.UntrackedIssue001.class.getName());
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOldEntities);
        gameBus.addListener(this::removeOldPlayer);
    }

    private void clearOldEntities(UpdateableLevel.RenderEnginesUpdated event) {
        var level = event.getLevel();
        clearClientCache(EntityTempManager.CAP_CACHE, level);
        clearClientCache(ShearableFurManager.CAP_CACHE, level);
        // A server in this game uses these too, and can be changing them right now. Without a level it has stopped
        if (level == null || !Minecraft.getInstance().hasSingleplayerServer())
            dev.uncandango.alltheleaks.leaks.common.mods.cold_sweat.UntrackedIssue001.removeFromSharedCaches(
                    entity -> entity.level().isClientSide() && entity.level() != level);
    }

    @SuppressWarnings("unchecked")
    private static void clearClientCache(SidedCapabilityCache<?, Entity> cache, ClientLevel level) {
        ((CapabilityCache<?, Entity>) CLIENT_CACHE.get(cache)).removeIf(entity -> entity.level() != level);
    }

    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        EntityTempManager.TEMP_MODIFIER_IMMUNITIES.remove(event.getOldPlayer());
    }
}
