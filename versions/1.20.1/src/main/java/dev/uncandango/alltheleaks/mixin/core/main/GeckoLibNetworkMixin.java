package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.network.GeckoLibNetwork;

// SingletonGeoAnimatable#registerSyncedAnimatable only calls this one. It can't be the target here, the Mixin of 1.20.1
// has no injectors for interfaces
@Mixin(value = GeckoLibNetwork.class, remap = false)
public class GeckoLibNetworkMixin {
    @WrapMethod(method = "registerSyncedAnimatable")
    private static void cancelIfBlockEntityOrEntity(GeoAnimatable animatable, Operation<Void> original) {
        if (!(animatable instanceof BlockEntity || animatable instanceof Entity))
            original.call(animatable);
    }
}
