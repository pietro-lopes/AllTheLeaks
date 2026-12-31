package dev.uncandango.alltheleaks.leaks.common.mods.cardinal;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.jaijorlon.cardinal.util.GCUtil;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent;

import java.util.Map;

@Issue(modId = "cardinal", versionRange = "[1.0.1,)", mixins = "main.CardinalForgeModEventsMixin", description = "Keeps client entities out of `GCUtil#ENTITY_MAP` and `GCUtil#ENTITY_MAP2`, only the server reads them. Removes the server entities when they leave the level and on level unload")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(GCUtil.class, "ENTITY_MAP", Map.class, true);
        ReflectionHelper.getFieldFromClass(GCUtil.class, "ENTITY_MAP2", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeEntity);
        gameBus.addListener(this::removeEntitiesOfLevel);
    }

    private void removeEntity(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide())
            return;
        var entity = event.getEntity();
        remove(GCUtil.ENTITY_MAP, entity.getClass(), entity);
        remove(GCUtil.ENTITY_MAP2, entity.getClass().getSuperclass(), entity);
    }

    // Not Map.remove(key, value), entities with the same id are equal
    private static void remove(Map<Integer, Entity> map, Class<?> type, Entity entity) {
        if (map.get(type.hashCode()) == entity) {
            map.remove(type.hashCode());
        }
    }

    private void removeEntitiesOfLevel(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide())
            return;
        GCUtil.ENTITY_MAP.values().removeIf(entity -> entity.level() == event.getLevel());
        GCUtil.ENTITY_MAP2.values().removeIf(entity -> entity.level() == event.getLevel());
    }
}
