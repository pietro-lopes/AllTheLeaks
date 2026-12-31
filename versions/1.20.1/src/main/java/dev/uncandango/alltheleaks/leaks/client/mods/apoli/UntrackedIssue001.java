package dev.uncandango.alltheleaks.leaks.client.mods.apoli;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.world.entity.LivingEntity;

import java.lang.invoke.VarHandle;

@Issue(modId = "apoli", versionRange = "[1.20.1-2.9.0.8,)", mixins = "main.ElytraLayerMixin", description = "Clears `ElytraLayer#livingEntity`, which the mod adds, after the elytra is rendered and on client level update")
public class UntrackedIssue001 {
    public static final VarHandle LIVING_ENTITY;

    static {
        LIVING_ENTITY = ReflectionHelper.getFieldFromClass(ElytraLayer.class, "livingEntity", LivingEntity.class,
                false);
    }

    public static void clear(ElytraLayer<?, ?> layer) {
        LIVING_ENTITY.set(layer, (LivingEntity) null);
    }
}
