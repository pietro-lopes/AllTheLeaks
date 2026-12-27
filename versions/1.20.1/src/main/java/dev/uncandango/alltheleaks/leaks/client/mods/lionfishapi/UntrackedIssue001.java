package dev.uncandango.alltheleaks.leaks.client.mods.lionfishapi;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;

@Issue(modId = "lionfishapi", versionRange = "[3.0,)", mixins = "main.LionfishModelAnimatorMixin", description = "Clears the last rendered entity of `ModelAnimator` on level update, the models of Cataclysm keep it")
public class UntrackedIssue001 {
    private static final VarHandle ENTITY = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.github.L_Ender.lionfishapi.client.model.Animations.ModelAnimator"), "entity",
            ReflectionHelper.getClass("com.github.L_Ender.lionfishapi.server.animation.IAnimatedEntity"), false);

    public static void clearEntity(Object model) {
        ENTITY.set(model, (Object) null);
    }
}
