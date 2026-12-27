package dev.uncandango.alltheleaks.leaks.common.mods.customnpcs;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

@Issue(modId = "customnpcs", versionRange = "[1.20.1.20260711,)", description = "Clears the entity of `MarkData#backup` when its level unloads. It is shared by every entity without the capability")
public class UntrackedIssue001 {
    private static final VarHandle BACKUP = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.controllers.data.MarkData"), "backup",
            ReflectionHelper.getClass("noppes.npcs.controllers.data.MarkData"), true);
    private static final VarHandle ENTITY = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.controllers.data.MarkData"), "entity", LivingEntity.class, false);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearEntity);
    }

    private void clearEntity(LevelEvent.Unload event) {
        var backup = (Object) BACKUP.get();
        var entity = (LivingEntity) ENTITY.get(backup);
        if (entity != null && entity.level() == event.getLevel())
            ENTITY.set(backup, (LivingEntity) null);
    }
}
