package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.client.render.block_entity.CorporeaCrystalCubeBlockEntityRenderer;

@Mixin(value = CorporeaCrystalCubeBlockEntityRenderer.class, remap = false)
public abstract class CorporeaCrystalCubeBlockEntityRendererMixin
        implements UpdateableLevel<CorporeaCrystalCubeBlockEntityRenderer> {
    @Shadow
    private ItemEntity entity;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // It is created again with the level of the next crystal cube that is drawn
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.entity = null;
    }
}
