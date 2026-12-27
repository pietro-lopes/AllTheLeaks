package dev.uncandango.alltheleaks.leaks.client.mods.vanillabackport;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;

@Issue(modId = "vanillabackport", versionRange = "[1.2.2,)", mixins = "main.CopperGolemModelMixin", description = "Clears the last rendered entity of `CopperGolemModel` on level update")
public class UntrackedIssue001 {
    private static final VarHandle ENTITY = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.blackgear.vanillabackport.client.level.model.entity.CopperGolemModel"),
            "entity",
            ReflectionHelper.getClass(
                    "com.blackgear.vanillabackport.common.level.entities.mob.animal.golem.copper_golem.CopperGolem"),
            false);

    public static void clearEntity(Object model) {
        ENTITY.set(model, (Object) null);
    }
}
