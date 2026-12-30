package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.UpdateablePlayer;
import eu.ha3.presencefootsteps.sound.player.DelayedSoundPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

// Sounds that were played are never removed from the list
@Mixin(value = DelayedSoundPlayer.class, remap = false)
public class DelayedSoundPlayerMixin
        implements
            UpdateableLevel<DelayedSoundPlayer>,
            UpdateablePlayer<DelayedSoundPlayer> {
    @Shadow
    @Final
    private List<?> pending;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
        UpdateablePlayer.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.pending.clear();
    }

    @Override
    public void atl$onClientPlayerUpdated(LocalPlayer player) {
        this.pending.clear();
    }
}
