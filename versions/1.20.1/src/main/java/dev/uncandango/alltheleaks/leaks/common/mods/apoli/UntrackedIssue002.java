package dev.uncandango.alltheleaks.leaks.common.mods.apoli;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import io.github.edwinmindcraft.apoli.common.component.EntityLinkedItemStackImpl;
import net.minecraft.world.entity.Entity;

import java.lang.invoke.MethodType;

@Issue(modId = "apoli", versionRange = "[1.20.1-2.9.0.8,)", mixins = "main.EntityLinkedItemStackImplMixin", description = "Keeps `EntityLinkedItemStackImpl#entity` in a weak reference. Items in a corpse or a chest hold their last owner")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(EntityLinkedItemStackImpl.class, "entity", Entity.class, false);
        ReflectionHelper.getMethodFromClass(EntityLinkedItemStackImpl.class, "getEntity",
                MethodType.methodType(Entity.class), false);
        ReflectionHelper.getMethodFromClass(EntityLinkedItemStackImpl.class, "setEntity",
                MethodType.methodType(void.class, Entity.class), false);
    }
}
