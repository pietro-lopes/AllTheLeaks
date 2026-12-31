package dev.uncandango.alltheleaks.leaks.common.mods.dotf;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.teamabyssalofficial.registry.EntityRegistry;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

@Issue(modId = "dotf", versionRange = "[0.5.2-R-1.20.1,)", mixins = "main.FloodEntityRegistryMixin", description = "Removes mobs from `EntityRegistry#FLOOD_FORMS` when they leave the level or the level is unloaded. The mod adds each one and never removes them", suspects = "net.teamabyssalofficial.registry.EntityRegistry#FLOOD_FORMS")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(EntityRegistry.class, "FLOOD_FORMS", List.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeMob);
        gameBus.addListener(this::removeMobsOfLevel);
    }

    // The mob on the client has the same id and equals this one
    private void removeMob(EntityLeaveLevelEvent event) {
        var entity = event.getEntity();
        if (entity instanceof Mob)
            removeIf(mob -> mob == entity);
    }

    // Also those that were created and never joined it
    private void removeMobsOfLevel(LevelEvent.Unload event) {
        removeIf(mob -> mob.level() == event.getLevel());
    }

    // The client and the server use the list. Without the mixin it isn't safe to remove something
    private static void removeIf(Predicate<Entity> filter) {
        if (EntityRegistry.FLOOD_FORMS instanceof CopyOnWriteArrayList<Entity> mobs)
            mobs.removeIf(filter);
    }
}
