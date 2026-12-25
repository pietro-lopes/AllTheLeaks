package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xox.labvorty.vortylib.init.VortyLibRenderTypes;
import xox.labvorty.weaversparadise.init.WeaversParadiseAttachmentTypes;

/** Same as the LivingRendererMixin of Weaver's Paradise, but reads the entity from the arguments instead of a field */
@Mixin(LivingEntityRenderer.class)
public class WeaversParadiseLivingRendererMixin {
    @SuppressWarnings({ "unchecked", "rawtypes" })
    @ModifyArg(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private RenderType atl$getPolychromaticType(RenderType renderType,
            @Local(argsOnly = true) LivingEntity entity) {
        return entity.getData(WeaversParadiseAttachmentTypes.CHROMATIC_SHIFT_ACTIVE.get())
                ? VortyLibRenderTypes.getEntityPolychromaticCull(
                        ((LivingEntityRenderer) (Object) this).getTextureLocation(entity))
                : renderType;
    }
}
