package dev.uncandango.alltheleaks.leaktest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.uncandango.alltheleaks.leaktest.LeakTest;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SavedData.class)
public class SavedDataMixin {
    // Domestication Innovation can't save a pet without an owner. The server would not finish stopping, and its world
    // stays locked
    @WrapOperation(method = "save(Ljava/io/File;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/SavedData;save(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag atlleaktest$keepSaving(SavedData data, CompoundTag tag, Operation<CompoundTag> original) {
        try {
            return original.call(data, tag);
        } catch (RuntimeException e) {
            // The client has already left the world when its server stops
            if (!LeakTest.isRunning())
                throw e;
            LeakTest.log("CAN'T SAVE " + data.getClass().getName() + ": " + e);
            return new CompoundTag();
        }
    }
}
