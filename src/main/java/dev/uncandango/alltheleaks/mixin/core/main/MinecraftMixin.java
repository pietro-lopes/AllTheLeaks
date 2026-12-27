package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//? if <=1.20.1 {
/*import net.minecraftforge.common.MinecraftForge;
*///?} else {
import net.neoforged.neoforge.common.NeoForge;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    //? if <=1.21.1 {
    @Inject(method = "updateLevelInEngines", at = @At("TAIL"))
    private void postUpdateLevelInEngines(ClientLevel level, CallbackInfo ci) {
    //?} else {
    /*@Inject(method = "updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;Z)V", at = @At("TAIL"))
    private void postUpdateLevelInEngines(ClientLevel level, boolean stopSound, CallbackInfo ci) {
    *///?}
        //? if <=1.20.1 {
        /*MinecraftForge.EVENT_BUS.post(new UpdateableLevel.RenderEnginesUpdated(level));
        *///?} else {
        NeoForge.EVENT_BUS.post(new UpdateableLevel.RenderEnginesUpdated(level));
        //?}
    }
}
