package dev.uncandango.alltheleaks.leaks.client.mods.woot_revived;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import wootrevived.api.WootFactoryMob;
import wootrevived.woot.events.client.GuideCacheLivingEntities;
import wootrevived.woot.registries.WootFactoryMobsRegistry;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Issue(modId = "woot_revived", versionRange = "[1.0.0,)", mixins = "main.GuideCacheLivingEntitiesMixin", description = "Clears `GuideCacheLivingEntities#livingEntities` on client level update, and fills it again for the new level when the guide needs it. The mod only does it when the player joins a world")
public class UntrackedIssue001 {
    private static final VarHandle LIVING_ENTITIES;

    static {
        LIVING_ENTITIES = ReflectionHelper.getFieldFromClass(GuideCacheLivingEntities.class, "livingEntities",
                Map.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(GuideCacheLivingEntities.class, "getLivingEntities",
                MethodType.methodType(Map.class), true);
        ReflectionHelper.getMethodFromClass(WootFactoryMobsRegistry.class, "getFactoryMobValues",
                MethodType.methodType(Collection.class), true);
        ReflectionHelper.getMethodFromClass(WootFactoryMob.class, "isBlacklisted",
                MethodType.methodType(boolean.class), false);
        ReflectionHelper.getMethodFromClass(WootFactoryMob.class, "getEntityType",
                MethodType.methodType(EntityType.class), false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearEntities);
    }

    private void clearEntities(UpdateableLevel.RenderEnginesUpdated event) {
        livingEntities().clear();
    }

    /** Before the guide reads the entities */
    public static void createEntities() {
        var level = Minecraft.getInstance().level;
        var entities = livingEntities();
        if (level == null || !entities.isEmpty())
            return;
        for (var mob : List.copyOf(WootFactoryMobsRegistry.getFactoryMobValues())) {
            if (mob.isBlacklisted())
                continue;
            try {
                if (mob.getEntityType().create(level) instanceof LivingEntity entity)
                    entities.put(mob.getEntityType(), entity);
            } catch (RuntimeException ignored) {
                // The mod also leaves out those that can't be created
            }
        }
    }

    private static Map<EntityType<?>, LivingEntity> livingEntities() {
        return (Map<EntityType<?>, LivingEntity>) LIVING_ENTITIES.get();
    }
}
