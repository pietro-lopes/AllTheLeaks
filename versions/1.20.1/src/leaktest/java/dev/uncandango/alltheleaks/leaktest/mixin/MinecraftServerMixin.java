package dev.uncandango.alltheleaks.leaktest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.uncandango.alltheleaks.leaktest.LeakTest;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    // Some blocks can't be sent to the client when a command placed them, that would crash the server
    @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V"))
    private void atlleaktest$keepRunning(ServerLevel level, BooleanSupplier hasTimeLeft, Operation<Void> original) {
        try {
            original.call(level, hasTimeLeft);
        } catch (RuntimeException e) {
            if (!LeakTest.inTestWorld())
                throw e;
            LeakTest.serverError(e);
        }
    }
}
