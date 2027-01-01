package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateablePlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.ModularUI", remap = false)
public abstract class NeoEcoAEModularUIMixin implements UpdateablePlayer<NeoEcoAEModularUIMixin> {
    @Shadow
    @Mutable
    @Final
    public Player player;

    @Inject(method = "<init>*", at = @At("TAIL"))
    private void atl$registerInstance(CallbackInfo ci) {
        // The server makes them too
        if (this.player instanceof LocalPlayer)
            UpdateablePlayer.register(this);
    }

    @Override
    public void atl$onClientPlayerUpdated(LocalPlayer player) {
        this.player = player;
    }
}
