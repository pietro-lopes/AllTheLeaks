package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.ReloadableResources.class)
public class ReloadableResourcesMixin {
    // Closed when a reload replaces them and when the server stops
    @Inject(method = "close", at = @At("HEAD"), remap = false)
    private void atl$trackOldResources(CallbackInfo ci) {
        var resources = (MinecraftServer.ReloadableResources) (Object) this;
        var managers = resources.managers();
        Trackable.startTracking(managers);
        // They do not hold the managers, so a mod can keep only one of them
        Trackable.startTracking(managers.getRecipeManager());
        Trackable.startTracking(managers.getCommands());
        Trackable.startTracking(resources.resourceManager());
        //? if >1.20.1 {
        Trackable.startTracking(managers.fullRegistries());
        //?} else {
        /*Trackable.startTracking(managers.getLootData());
        *///?}
    }
}
