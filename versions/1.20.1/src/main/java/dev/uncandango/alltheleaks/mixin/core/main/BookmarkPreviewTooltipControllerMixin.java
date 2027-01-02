package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.UpdateablePlayer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// By name, the class is not in the JEI version that we compile against
@Mixin(targets = "mezz.jei.gui.overlay.bookmarks.BookmarkPreviewTooltipController", remap = false)
public class BookmarkPreviewTooltipControllerMixin implements UpdateableLevel<Object>, UpdateablePlayer<Object> {
    @Shadow
    private Screen lastScreen;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
        UpdateablePlayer.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.lastScreen = null;
    }

    @Override
    public void atl$onClientPlayerUpdated(LocalPlayer player) {
        this.lastScreen = null;
    }
}
