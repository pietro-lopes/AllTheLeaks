package dev.uncandango.alltheleaks.leaktest.mixin;

import dev.uncandango.alltheleaks.leaktest.LeakTest;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.neoforged.neoforge.network.handlers.ClientPayloadHandler", remap = false)
public class ClientPayloadHandlerMixin {
    // Some menus can't be read by the client when their block was placed by a command, that would end the test
    @Redirect(method = "handle(Lnet/neoforged/neoforge/network/payload/AdvancedOpenScreenPayload;Lnet/neoforged/neoforge/network/handling/IPayloadContext;)V", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/handling/IPayloadContext;disconnect(Lnet/minecraft/network/chat/Component;)V"))
    private static void atlleaktest$stayConnected(IPayloadContext context, Component reason) {
        if (LeakTest.inTestWorld()) {
            LeakTest.log("BAD MENU " + reason.getString());
        } else {
            context.disconnect(reason);
        }
    }
}
