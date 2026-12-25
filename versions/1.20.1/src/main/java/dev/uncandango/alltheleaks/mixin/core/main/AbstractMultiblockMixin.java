package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.common.mods.patchouli.UntrackedIssue001;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.common.multiblock.AbstractMultiblock;

import java.util.Map;

@Mixin(value = AbstractMultiblock.class, remap = false)
public class AbstractMultiblockMixin implements UntrackedIssue001.LevelHolder {
    @Shadow
    Level world;
    @Shadow
    @Final
    private transient Map<BlockPos, BlockEntity> teCache;

    @Inject(method = "setWorld", at = @At("HEAD"))
    private void atl$track(Level level, CallbackInfo ci) {
        if (level != null)
            UntrackedIssue001.track(this);
    }

    @Override
    public void atl$forgetLevel(LevelAccessor level) {
        if (this.world == level)
            this.world = null;
        // Only the book pages fill it, on the client thread
        if (level.isClientSide())
            this.teCache.clear();
    }
}
