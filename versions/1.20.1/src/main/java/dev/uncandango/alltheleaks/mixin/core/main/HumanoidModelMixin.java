package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.client.mods.musketmod.UntrackedIssue001;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Only used with Musket Mod
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin implements UpdateableLevel<HumanoidModel<?>> {
    @Inject(method = "<init>*", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        try {
            UntrackedIssue001.clear((HumanoidModel<?>) (Object) this);
        } catch (LinkageError ignored) {
            // The integrity check failed, the mod stays as it is
        }
    }
}
