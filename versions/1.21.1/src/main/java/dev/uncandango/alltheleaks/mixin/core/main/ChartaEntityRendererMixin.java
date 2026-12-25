package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.sugar.Local;
import dev.lucaargolo.charta.client.ChartaModClient;
import dev.lucaargolo.charta.mixed.LeashableMixed;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Same as the EntityRendererMixin of Charta, but reads the leashed entity from the arguments instead of a field */
@Mixin(EntityRenderer.class)
public class ChartaEntityRendererMixin {
    @ModifyArg(method = "renderLeash", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private RenderType atl$getIronLeash(RenderType renderType,
            @Local(argsOnly = true, ordinal = 0) Entity leashedEntity) {
        return leashedEntity instanceof LeashableMixed mixed && mixed.charta_isIronLeash()
                ? ChartaModClient.getRenderTypeManager().ironLeash()
                : renderType;
    }
}
