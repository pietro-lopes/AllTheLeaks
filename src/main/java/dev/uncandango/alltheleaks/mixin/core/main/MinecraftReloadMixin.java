package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.feature.client.mods.minecraft.WarnStartupReload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

@Mixin(Minecraft.class)
public class MinecraftReloadMixin {
    @Shadow
    @Nullable
    private Overlay overlay;

    @Inject(method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;", at = @At("HEAD"))
    private void atl$warnReload(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        WarnStartupReload.onReload(this.overlay instanceof LoadingOverlay);
    }

    @Inject(method = "delayTextureReload", at = @At("HEAD"))
    private void atl$warnDelayedReload(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        WarnStartupReload.onDelayed();
    }

    @Inject(method = "clearResourcePacksOnError", at = @At("HEAD"))
    //? if <=1.20.1 {
    /*private void atl$warnError(Throwable error, Component message, CallbackInfo ci) {
    *///?} else {
    private void atl$warnError(Throwable error, Component message, @Coerce Object cookie, CallbackInfo ci) {
    //?}
        WarnStartupReload.onError(error);
    }

    @Inject(method = "onGameLoadFinished", at = @At("HEAD"))
    private void atl$loaded(CallbackInfo ci) {
        WarnStartupReload.onLoaded();
    }
}
