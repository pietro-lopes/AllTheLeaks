package dev.uncandango.alltheleaks.mixin.core.main;

import com.lowdragmc.lowdraglib.client.model.forge.LDLRendererModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraftforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = LDLRendererModel.RendererBakedModel.class, remap = false)
public class RendererBakedModelMixin {
    @Shadow
    @Final
    public static ThreadLocal<ModelData> CURRENT_MODEL_DATA;

    @Shadow
    @Final
    public static ThreadLocal<RenderType> CURRENT_RENDER_TYPE;

    // The mod does the same for the quads that are not rebaked
    @Inject(method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/minecraftforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;", at = @At(value = "INVOKE", target = "Lcom/lowdragmc/lowdraglib/client/model/custommodel/CustomBakedModel;reBakeCustomQuads(Ljava/util/List;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;F)Ljava/util/List;", shift = At.Shift.AFTER))
    private void atl$removeModelData(CallbackInfoReturnable<List<BakedQuad>> cir) {
        CURRENT_MODEL_DATA.remove();
        CURRENT_RENDER_TYPE.remove();
    }
}
