package dev.uncandango.alltheleaks.leaks.common.mods.apugli;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.lang.invoke.MethodType;

@Issue(modId = "apugli", versionRange = "[2.10.2+1.20.1-forge,2.10.4+1.20.1-forge]", mixins = "main.ApugliItemStackMixinSquared", description = "Keeps `ItemStack#apugli$entity`, which the mod adds, in a weak reference. Items in a corpse or a chest hold their last owner")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ItemStack.class, "apugli$entity", Entity.class, false);
        ReflectionHelper.getMethodFromClass(ItemStack.class, "apugli$getEntity", MethodType.methodType(Entity.class),
                false);
        ReflectionHelper.getMethodFromClass(ItemStack.class, "apugli$setEntity",
                MethodType.methodType(void.class, Entity.class), false);
    }
}
