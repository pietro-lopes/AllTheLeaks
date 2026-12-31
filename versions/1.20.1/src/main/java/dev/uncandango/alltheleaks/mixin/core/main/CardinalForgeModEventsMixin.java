package dev.uncandango.alltheleaks.mixin.core.main;

import net.jaijorlon.cardinal.event.ModEvents;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModEvents.ForgeModEvents.class, remap = false)
public class CardinalForgeModEventsMixin {
    // It only stores the entity, and the maps are only read when the server adds an entity
    @Inject(method = "onEntityJoinLevel", at = @At("HEAD"), cancellable = true)
    private static void atl$skipClientEntities(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (event.getLevel().isClientSide()) {
            ci.cancel();
        }
    }
}
