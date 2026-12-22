package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ATLItemStackMixin implements UpdateableLevel<ItemStack> {
    @Shadow
    private Entity entityRepresentation;

    @Shadow
    public abstract boolean isEmpty();

    @Inject(method = "setEntityRepresentation", at = @At("HEAD"))
    private void atl$trackClientEntity(@Nullable Entity entity, CallbackInfo ci) {
        if (entity != null && entity != this.entityRepresentation && !this.isEmpty() && entity.level().isClientSide()) {
            UpdateableLevel.register(this);
        }
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        // Set the field directly, the setter ignores stacks that became empty
        if (this.entityRepresentation != null && this.entityRepresentation.level().isClientSide()
                && this.entityRepresentation.level() != level) {
            this.entityRepresentation = null;
        }
    }
}
