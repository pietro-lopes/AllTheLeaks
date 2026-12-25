package dev.uncandango.alltheleaks.mixin.core.main;

import com.teamabnormals.upgrade_aquatic.client.model.SonarWaveModel;
import com.teamabnormals.upgrade_aquatic.common.entity.projectile.SonarWave;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SonarWaveModel.class, remap = false)
public class SonarWaveModelMixin implements UpdateableLevel<SonarWaveModel> {
    @Shadow
    private SonarWave sonarWave;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.sonarWave = null;
    }
}
