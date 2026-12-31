package dev.uncandango.alltheleaks.mixin.core.main;

import net.minecraft.world.entity.Entity;
import net.teamabyssalofficial.registry.EntityRegistry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Mixin(value = EntityRegistry.class, remap = false)
public class FloodEntityRegistryMixin {
    @Mutable
    @Shadow
    @Final
    public static List<Entity> FLOOD_FORMS;

    // Mobs are added by the client and the server, so they can only be removed from a list that allows that
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void atl$useSafeList(CallbackInfo ci) {
        FLOOD_FORMS = new CopyOnWriteArrayList<>(FLOOD_FORMS);
    }
}
