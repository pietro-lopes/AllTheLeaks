package dev.uncandango.alltheleaks.mixin.core.main;

import java.util.List;
import java.util.Map;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.diebuddies.physics.ServerPhysicsMod", remap = false)
public class ServerPhysicsModMixin {
    @Shadow
    private Map<Level, List<?>> fallingBlocks;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.addListener(this::atl$removeLevel);
    }

    @Unique
    private void atl$removeLevel(LevelEvent.Unload event) {
        fallingBlocks.remove(event.getLevel());
    }
}
