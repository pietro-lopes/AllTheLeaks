package dev.uncandango.alltheleaks.mixin.core.main;

import com.RFE.RFEmod.util.AbsurdGuard;
import com.google.common.collect.MapMaker;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = AbsurdGuard.class, remap = false)
public class AbsurdGuardMixin {
    @Shadow
    @Final
    @Mutable
    private static Map<Object, LivingEntity> HEALTH_ITEMS;

    // The key is the health in the synced data of the entity, which holds the entity too. So a map that only has weak
    // keys never forgets it. The mod can cancel the removal of an entity, so it can't be removed when it leaves
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void atl$holdEntitiesWeakly(CallbackInfo ci) {
        HEALTH_ITEMS = new MapMaker().weakKeys().weakValues().makeMap();
    }
}
