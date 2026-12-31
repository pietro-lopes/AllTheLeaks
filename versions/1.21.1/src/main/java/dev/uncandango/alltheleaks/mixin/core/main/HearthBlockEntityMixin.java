package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.momosoftworks.coldsweat.common.blockentity.HearthBlockEntity;
import dev.uncandango.alltheleaks.leaks.common.mods.cold_sweat.UntrackedIssue002;
import net.neoforged.bus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(value = HearthBlockEntity.class, remap = false)
public class HearthBlockEntityMixin {
    @WrapWithCondition(method = "<init>*", at = @At(value = "INVOKE", target = "Lnet/neoforged/bus/api/IEventBus;addListener(Ljava/util/function/Consumer;)V"))
    private boolean atl$useSharedListener(IEventBus bus, Consumer<?> listener) {
        try {
            UntrackedIssue002.addHearth((HearthBlockEntity) (Object) this);
            return false;
        } catch (LinkageError ignored) {
            // The integrity check of the issue failed, so the hearth needs its own listener
            return true;
        }
    }
}
