package dev.uncandango.alltheleaks.leaks.client.mods.quark;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;

@Issue(modId = "quark", versionRange = "[4.0-462,)", mixins = "main.ToretoiseModelMixin", description = "Clears `ToretoiseModel#entity` on level update")
public class UntrackedIssue001 {
    private static final VarHandle ENTITY = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("org.violetmoon.quark.content.mobs.client.model.ToretoiseModel"), "entity",
            ReflectionHelper.getClass("org.violetmoon.quark.content.mobs.entity.Toretoise"), false);

    public static void clearEntity(Object model) {
        ENTITY.set(model, (Object) null);
    }
}
