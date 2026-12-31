package dev.uncandango.alltheleaks.mixin.core.main;

import com.brandon3055.draconicevolution.client.render.item.RenderModularBow;
import com.brandon3055.draconicevolution.client.render.item.RenderModularStaff;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = { RenderModularStaff.class, RenderModularBow.class }, remap = false)
public class DraconicToolRendererMixin implements UpdateableLevel<Object> {
    @Shadow(remap = false)
    protected LivingEntity entity;
    @Shadow(remap = false)
    protected ClientLevel world;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // Both are set again before each render
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.entity = null;
        this.world = null;
    }
}
