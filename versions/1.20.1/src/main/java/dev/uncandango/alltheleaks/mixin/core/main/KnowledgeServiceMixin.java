package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.uncandango.alltheleaks.utils.WeakListeners;
import gripe._90.appliede.me.service.KnowledgeService;
import net.minecraftforge.eventbus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Mixin(value = KnowledgeService.class, remap = false)
public class KnowledgeServiceMixin {
    // Keeps the listeners for as long as the service exists
    @Unique
    private List<Consumer<?>> atl$listeners;

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/eventbus/api/IEventBus;addListener(Ljava/util/function/Consumer;)V"))
    private void atl$listenWeakly(IEventBus bus, Consumer<?> listener, Operation<Void> original) {
        if (this.atl$listeners == null)
            this.atl$listeners = new ArrayList<>(2);
        this.atl$listeners.add(listener);
        WeakListeners.add(bus, listener);
    }
}
