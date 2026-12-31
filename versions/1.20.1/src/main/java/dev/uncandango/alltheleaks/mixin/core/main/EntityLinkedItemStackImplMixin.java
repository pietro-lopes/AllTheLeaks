package dev.uncandango.alltheleaks.mixin.core.main;

import io.github.edwinmindcraft.apoli.common.component.EntityLinkedItemStackImpl;
import net.minecraft.world.entity.Entity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.ref.WeakReference;

@Mixin(value = EntityLinkedItemStackImpl.class, remap = false)
public class EntityLinkedItemStackImplMixin {
    @Unique
    private WeakReference<Entity> atl$entity;

    @Redirect(method = "setEntity", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = "Lio/github/edwinmindcraft/apoli/common/component/EntityLinkedItemStackImpl;entity:Lnet/minecraft/world/entity/Entity;"))
    private void atl$setWeakly(EntityLinkedItemStackImpl instance, Entity entity) {
        // It is set often, mostly to the same one
        if (atl$getWeakly(instance) != entity)
            atl$entity = entity == null ? null : new WeakReference<>(entity);
    }

    @Redirect(method = "getEntity", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lio/github/edwinmindcraft/apoli/common/component/EntityLinkedItemStackImpl;entity:Lnet/minecraft/world/entity/Entity;"))
    private Entity atl$getWeakly(EntityLinkedItemStackImpl instance) {
        return atl$entity == null ? null : atl$entity.get();
    }
}
