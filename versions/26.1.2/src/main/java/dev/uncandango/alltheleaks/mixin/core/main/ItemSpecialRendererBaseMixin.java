package dev.uncandango.alltheleaks.mixin.core.main;

import de.maxhenkel.easyvillagers.items.render.ItemSpecialRendererBase;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemSpecialRendererBase.class, remap = false)
public abstract class ItemSpecialRendererBaseMixin implements UpdateableLevel<ItemSpecialRendererBase<?, ?>> {
    @Shadow
    protected BlockEntityRenderState renderState;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        // Created again when the item is rendered
        this.renderState = null;
    }
}
