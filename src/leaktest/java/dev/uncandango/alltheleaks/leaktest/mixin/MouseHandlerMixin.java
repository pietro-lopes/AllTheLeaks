package dev.uncandango.alltheleaks.leaktest.mixin;

import dev.uncandango.alltheleaks.leaktest.LeakTest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    // Each menu that closes would take the mouse, and each one that opens would put it in the middle of the window. The
    // game thinks its window is active until it loses the focus, also when it never had it
    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void atlleaktest$leaveMouse(CallbackInfo ci) {
        //? if <=1.21.1 {
        /*long window = Minecraft.getInstance().getWindow().getWindow();
        *///?} else {
        long window = Minecraft.getInstance().getWindow().handle();
        //?}
        if (LeakTest.isRunning() && GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_FALSE)
            ci.cancel();
    }
}
