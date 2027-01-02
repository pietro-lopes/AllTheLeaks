package dev.uncandango.alltheleaks.mixin.core.main;

import com.wdiscute.starcatcher.locators.FishRadarLayer;
import com.wdiscute.starcatcher.locators.FishTrackerLayer;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.UpdateablePlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = { FishRadarLayer.class, FishTrackerLayer.class }, remap = false)
public class StarcatcherLayerMixin implements UpdateableLevel<Object>, UpdateablePlayer<Object> {
    @Shadow(remap = false)
    Player player;
    @Shadow(remap = false)
    ClientLevel level;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
        UpdateablePlayer.register(this);
    }

    // The layers set both again before they use them, in the next frame that shows the HUD

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.level = null;
        this.player = null;
    }

    @Override
    public void atl$onClientPlayerUpdated(LocalPlayer player) {
        this.player = null;
    }
}
