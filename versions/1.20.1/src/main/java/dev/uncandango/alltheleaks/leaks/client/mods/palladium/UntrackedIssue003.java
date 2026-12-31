package dev.uncandango.alltheleaks.leaks.client.mods.palladium;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.threetag.palladium.compat.geckolib.renderlayer.GeckoRenderLayer;
import net.threetag.palladium.compat.geckolib.renderlayer.GeckoRenderLayerModel;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "palladium", versionRange = "[4.5.11,)", mixins = "main.GeckoRenderLayerMixin", description = "Clears `GeckoRenderLayerModel#currentEntity` after the layer is rendered")
public class UntrackedIssue003 {
    public static final VarHandle CURRENT_ENTITY;

    static {
        CURRENT_ENTITY = ReflectionHelper.getFieldFromClass(GeckoRenderLayerModel.class, "currentEntity", Entity.class,
                false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(GeckoRenderLayer.class, "getModel",
                MethodType.methodType(GeckoRenderLayerModel.class), false);
    }

    public static void clear(Object layer) {
        CURRENT_ENTITY.set(((GeckoRenderLayer) layer).getModel(), (Entity) null);
    }
}
