package dev.uncandango.alltheleaks.leaks.client.mods.musketmod;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.lang.invoke.VarHandle;

@Issue(modId = "musketmod", versionRange = "[1.5.4,)", mixins = "main.HumanoidModelMixin", description = "Clears the last rendered entity that the mod adds to `HumanoidModel#entity` and `SkeletonModel#mob` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle ENTITY;
    public static final VarHandle MOB;

    static {
        ENTITY = ReflectionHelper.getFieldFromClass(HumanoidModel.class, "entity", LivingEntity.class, false);
        MOB = ReflectionHelper.getFieldFromClass(SkeletonModel.class, "mob", Mob.class, false);
    }

    public static void clear(HumanoidModel<?> model) {
        ENTITY.set(model, (LivingEntity) null);
        if (model instanceof SkeletonModel<?> skeleton)
            MOB.set(skeleton, (Mob) null);
    }
}
