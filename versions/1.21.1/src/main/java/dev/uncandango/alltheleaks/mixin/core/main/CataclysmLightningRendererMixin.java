package dev.uncandango.alltheleaks.mixin.core.main;

import com.github.L_Ender.cataclysm.client.render.entity.Boltstrike_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.Death_Laser_beam_Renderer;
import com.github.L_Ender.cataclysm.client.render.etc.LightningRender;
import com.github.L_Ender.cataclysm.client.render.layer.Maledictus_Cicle_Layer;
import com.github.L_Ender.cataclysm.client.render.layer.Scylla_Anchor_Layer;
import com.github.L_Ender.cataclysm.client.render.layer.Scylla_Eye_Spark_Layer;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.UUID;

@Mixin(value = { Boltstrike_Renderer.class, Death_Laser_beam_Renderer.class, Maledictus_Cicle_Layer.class,
        Scylla_Anchor_Layer.class, Scylla_Eye_Spark_Layer.class }, remap = false)
public class CataclysmLightningRendererMixin implements UpdateableLevel<Object> {
    @Shadow(remap = false)
    private Map<UUID, LightningRender> lightningRenderMap;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // Their entries are only removed when a dead entity is rendered
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.lightningRenderMap.clear();
    }
}
