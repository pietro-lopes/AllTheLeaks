package dev.uncandango.alltheleaks.mixin.core.main;

import net.minecraft.world.level.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.ChunkRenderInfo", remap = false)
public class ChunkRenderInfoMixin {
    @Shadow
    BlockAndTintGetter blockView;

    @Inject(method = "release", at = @At("TAIL"))
    private void atl$releaseBlockView(CallbackInfo ci) {
        // It is set again by prepare() before each chunk
        this.blockView = null;
    }
}
