package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.common.mods.patchouli.UntrackedIssue001;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.common.multiblock.AbstractMultiblock;

@Mixin(value = AbstractMultiblock.class, remap = false)
public class AbstractMultiblockMixin {
    @Inject(method = "setWorld", at = @At("HEAD"))
    private void atl$trackMultiblock(Level world, CallbackInfo ci) {
        if (world != null) {
            UntrackedIssue001.UsedMultiblocks.add((AbstractMultiblock) (Object) this);
        }
    }
}
