package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.uncandango.alltheleaks.leaks.common.mods.mts.UntrackedIssue001;
import mcinterface1211.WrapperWorld;
import net.neoforged.bus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = WrapperWorld.class, remap = false)
public class WrapperWorldMixin {
    @WrapWithCondition(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/neoforged/bus/api/IEventBus;register(Ljava/lang/Object;)V"))
    private boolean atl$useSharedListener(IEventBus bus, Object wrapper) {
        try {
            UntrackedIssue001.registerSharedListener();
            return false;
        } catch (LinkageError ignored) {
            // The integrity check of the issue failed, so the wrapper needs its own listeners
            return true;
        }
    }
}
