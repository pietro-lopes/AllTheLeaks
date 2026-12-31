package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.network.Connection;
//? if >1.20.1 {
import net.minecraft.network.DisconnectionDetails;
//?} else {
/*import net.minecraft.network.chat.Component;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** It holds the packet listener and the listener holds it, so this finds both, with the player, level and recipes of the listener */
@Mixin(Connection.class)
public class ConnectionMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        return Connection.class;
    }

    // Also called when the other side closed it
    //? if >1.20.1 {
    @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At("HEAD"))
    private void atl$trackClosed(DisconnectionDetails details, CallbackInfo ci) {
    //?} else {
    /*@Inject(method = "disconnect(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"))
    private void atl$trackClosed(Component reason, CallbackInfo ci) {
    *///?}
        Trackable.startTracking(this);
    }
}
