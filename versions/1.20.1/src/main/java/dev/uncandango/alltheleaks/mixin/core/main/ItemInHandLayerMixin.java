package dev.uncandango.alltheleaks.mixin.core.main;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.uncandango.alltheleaks.leaks.client.mods.roundabout.UntrackedIssue001;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Only used with Roundabout
@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin implements UpdateableLevel<ItemInHandLayer<?, ?>> {
    @Inject(method = "<init>*", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("RETURN"))
    private void atl$clearStoredEntity(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            LivingEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        atl$clear();
    }

    // The mod can cancel the rendering, then the entity is still there
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        atl$clear();
    }

    @Unique
    private void atl$clear() {
        try {
            UntrackedIssue001.clear((ItemInHandLayer<?, ?>) (Object) this);
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
