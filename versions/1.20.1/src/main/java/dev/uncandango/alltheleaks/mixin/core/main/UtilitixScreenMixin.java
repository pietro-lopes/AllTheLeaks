package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.melanx.utilitix.content.brewery.ScreenAdvancedBrewery;
import de.melanx.utilitix.content.crudefurnace.ScreenCrudeFurnace;
import de.melanx.utilitix.content.experiencecrystal.ScreenExperienceCrystal;
import dev.uncandango.alltheleaks.utils.WeakListeners;
import net.minecraftforge.eventbus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(value = { ScreenAdvancedBrewery.class, ScreenCrudeFurnace.class, ScreenExperienceCrystal.class }, remap = false)
public class UtilitixScreenMixin {
    // Keeps the listener for as long as the screen exists
    @Unique
    private Consumer<?> atl$listener;

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/eventbus/api/IEventBus;addListener(Ljava/util/function/Consumer;)V"))
    private void atl$listenWeakly(IEventBus bus, Consumer<?> listener, Operation<Void> original) {
        this.atl$listener = listener;
        WeakListeners.add(bus, listener);
    }
}
