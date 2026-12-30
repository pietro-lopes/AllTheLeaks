package dev.uncandango.alltheleaks.mixin.core.main;

import codechicken.lib.render.lighting.LightMatrix;
import dev.uncandango.alltheleaks.leaks.client.mods.codechickenlib.EmptyLevel;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.BlockAndTintGetter;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LightMatrix.class, remap = false)
public abstract class LightMatrixMixin implements UpdateableLevel<LightMatrix> {
    @Shadow
    public BlockAndTintGetter access;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        // Not null, a thread that builds chunks can still be using it
        this.access = EmptyLevel.INSTANCE;
    }
}
