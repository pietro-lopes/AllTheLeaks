package dev.uncandango.alltheleaks.leaks.common.mods.adaptive_performance_tweaks;

import de.markusbordihn.adaptiveperformancetweaks.entity.CommonEntityEventHandler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.lang.invoke.MethodType;

@Issue(modId = "adaptive_performance_tweaks", versionRange = "[12.2.0,)", description = "Stops tracking entities in levels that are not part of the server, nothing tells when they leave those", suspects = {
        "de.markusbordihn.adaptiveperformancetweaks.core.entity.CoreEntityManager#entityMap",
        "de.markusbordihn.adaptiveperformancetweaks.core.entity.CoreEntityManager#entityMapPerChunk",
        "de.markusbordihn.adaptiveperformancetweaks.core.entity.CoreEntityManager#entityMapGlobal",
        "de.markusbordihn.adaptiveperformancetweaks.core.entity.CoreEntityManager#entityChunkKeyMap" })
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CommonEntityEventHandler.class, "handleEntityLeaveLevel",
                MethodType.methodType(void.class, Entity.class, Level.class), true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::forgetFakeLevel);
    }

    // Supplementaries tries out the buckets of every mod in such a level, those with a mob add it there
    private void forgetFakeLevel(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.getServer().getLevel(level.dimension()) != level)
            CommonEntityEventHandler.handleEntityLeaveLevel(event.getEntity(), level);
    }
}
