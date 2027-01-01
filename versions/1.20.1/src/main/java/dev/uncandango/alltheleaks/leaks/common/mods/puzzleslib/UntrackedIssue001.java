package dev.uncandango.alltheleaks.leaks.common.mods.puzzleslib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import fuzs.puzzleslib.api.capability.v3.data.CapabilityComponent;
import fuzs.puzzleslib.impl.capability.v3.GlobalCapabilityRegister;
import fuzs.puzzleslib.impl.capability.v3.data.ForgeCapabilityKey;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Issue(modId = "puzzleslib", versionRange = "[8.1.28,)", description = "Replaces `ForgeCapabilityKey#fallback` when its holder was removed, it is given out for entities that have lost their capabilities and keeps the last one", suspects = {
        "fuzs.puzzleslib.api.capability.v3.data.CapabilityComponent#holder",
        "fuzs.puzzleslib.impl.capability.v3.data.CapabilityAdapter#component",
        "fuzs.puzzleslib.impl.capability.v3.ForgeCapabilityController#capabilityData",
        "fuzs.fantasticwings.init.ModRegistry#FLIGHT_CAPABILITY",
        "fuzs.fantasticwings.client.audio.WingsSound#flight" }, through = "fuzs.puzzleslib.impl.capability.v3.data.ForgeEntityCapabilityKey")
public class UntrackedIssue001 {
    public static final int INTERVAL = 100;
    public static final VarHandle REGISTER;
    public static final VarHandle FALLBACK;
    public static final VarHandle FACTORY;
    public static final VarHandle HOLDER;

    static {
        REGISTER = ReflectionHelper.getFieldFromClass(GlobalCapabilityRegister.class, "REGISTER", Map.class, true);
        FALLBACK = ReflectionHelper.getFieldFromClass(ForgeCapabilityKey.class, "fallback", CapabilityComponent.class,
                false);
        FACTORY = ReflectionHelper.getFieldFromClass(ForgeCapabilityKey.class, "capabilityFactory", Supplier.class,
                false);
        HOLDER = ReflectionHelper.getFieldFromClass(CapabilityComponent.class, "holder", Object.class, false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::releaseRemoved);
    }

    private void releaseRemoved(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.getServer().getTickCount() % INTERVAL == 0)
            release(Entity::isRemoved);
    }

    /**
     * A mod can ask for a removed entity at any time, so this is done regularly instead of on an event. A new component
     * instead of null, because the mod logs a warning each time that there is none
     */
    public static void release(Predicate<Entity> old) {
        for (var key : ((Map<?, ?>) REGISTER.get()).values()) {
            if (!(key instanceof ForgeCapabilityKey<?, ?> forgeKey))
                continue;
            var fallback = (CapabilityComponent<?>) FALLBACK.get(forgeKey);
            if (fallback != null && HOLDER.get(fallback) instanceof Entity entity && old.test(entity)) {
                var unused = (CapabilityComponent<?>) ((Supplier<?>) FACTORY.get(forgeKey)).get();
                FALLBACK.compareAndSet(forgeKey, fallback, unused);
            }
        }
    }
}
