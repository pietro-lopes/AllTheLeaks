package dev.uncandango.alltheleaks.mixin.core.main;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.ref.WeakReference;

// Apugli adds the field and all methods that use it with a mixin, this one has to be applied after it. Each method has to
// be named, or it would find an empty field
@Mixin(value = ItemStack.class, priority = 1500)
public class ApugliItemStackMixinSquared {
    @Unique
    private static final String APUGLI_MIXIN = "net.merchantpug.apugli.mixin.xplatform.common.ItemStackMixin";
    @Unique
    private static final String APUGLI_ENTITY = "Lnet/minecraft/world/item/ItemStack;apugli$entity:Lnet/minecraft/world/entity/Entity;";

    @Unique
    private WeakReference<Entity> atl$apugliEntity;

    @Unique
    private Entity atl$getApugliEntity() {
        return atl$apugliEntity == null ? null : atl$apugliEntity.get();
    }

    @Redirect(method = "apugli$setEntity", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = APUGLI_ENTITY), remap = false)
    private void atl$setWeakly(ItemStack instance, Entity entity) {
        // It is set often, mostly to the same one
        if (atl$getApugliEntity() != entity)
            atl$apugliEntity = entity == null ? null : new WeakReference<>(entity);
    }

    @Redirect(method = "apugli$getEntity", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = APUGLI_ENTITY), remap = false)
    private Entity atl$getWeakly(ItemStack instance) {
        return atl$getApugliEntity();
    }

    @TargetHandler(mixin = APUGLI_MIXIN, name = "apugli$copyNewParams")
    @Redirect(method = "@MixinSquared:Handler", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = APUGLI_ENTITY), remap = false)
    private Entity atl$copyNewParams(ItemStack instance) {
        return atl$getApugliEntity();
    }

    @TargetHandler(mixin = APUGLI_MIXIN, name = "apugli$captureDamageValue")
    @Redirect(method = "@MixinSquared:Handler", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = APUGLI_ENTITY), remap = false)
    private Entity atl$captureDamageValue(ItemStack instance) {
        return atl$getApugliEntity();
    }

    @TargetHandler(mixin = APUGLI_MIXIN, name = "apugli$executeDurabilityChangeActions")
    @Redirect(method = "@MixinSquared:Handler", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = APUGLI_ENTITY), remap = false)
    private Entity atl$executeDurabilityChangeActions(ItemStack instance) {
        return atl$getApugliEntity();
    }

    @TargetHandler(mixin = APUGLI_MIXIN, name = "apugli$getUseAction")
    @Redirect(method = "@MixinSquared:Handler", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = APUGLI_ENTITY), remap = false)
    private Entity atl$getUseAction(ItemStack instance) {
        return atl$getApugliEntity();
    }

    @TargetHandler(mixin = APUGLI_MIXIN, name = "apugli$getMaxUseTime")
    @Redirect(method = "@MixinSquared:Handler", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = APUGLI_ENTITY), remap = false)
    private Entity atl$getMaxUseTime(ItemStack instance) {
        return atl$getApugliEntity();
    }
}
