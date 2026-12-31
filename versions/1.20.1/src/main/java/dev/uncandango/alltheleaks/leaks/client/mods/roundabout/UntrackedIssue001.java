package dev.uncandango.alltheleaks.leaks.client.mods.roundabout;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.Entity;

import java.lang.invoke.VarHandle;

@Issue(modId = "roundabout", versionRange = "[2.9.6,)", mixins = "main.ItemInHandLayerMixin", description = "Clears `ItemInHandLayer#stored$Ent`, which the mod adds, after the items are rendered and on client level update")
public class UntrackedIssue001 {
    public static final VarHandle STORED_ENTITY;

    static {
        STORED_ENTITY = ReflectionHelper.getFieldFromClass(ItemInHandLayer.class, "stored$Ent", Entity.class, false);
    }

    public static void clear(ItemInHandLayer<?, ?> layer) {
        STORED_ENTITY.set(layer, (Entity) null);
    }
}
