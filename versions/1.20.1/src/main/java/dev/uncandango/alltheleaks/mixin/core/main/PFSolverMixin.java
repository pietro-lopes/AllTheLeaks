package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.UpdateablePlayer;
import eu.ha3.presencefootsteps.world.PFSolver;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The steps that are cached for each position have the entity that made them
@Mixin(value = PFSolver.class, remap = false)
public class PFSolverMixin implements UpdateableLevel<PFSolver>, UpdateablePlayer<PFSolver> {
    @Shadow
    @Final
    private Long2ObjectOpenHashMap<?> associationCache;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
        UpdateablePlayer.register(this);
    }

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.associationCache.clear();
    }

    @Override
    public void atl$onClientPlayerUpdated(LocalPlayer player) {
        this.associationCache.clear();
    }
}
