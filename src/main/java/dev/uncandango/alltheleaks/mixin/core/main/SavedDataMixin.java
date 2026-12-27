//? if >1.20.1 {
package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.nbt.CompoundTag;
//? if <=1.21.1 {
import net.minecraft.world.level.saveddata.SavedData;
//?} else {
/*import net.minecraft.world.level.storage.SavedDataStorage;
*///?}
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.file.Path;

//? if <=1.21.1 {
@Mixin(SavedData.class)
//?} else {
/*@Mixin(SavedDataStorage.class)
*///?}
public class SavedDataMixin {
    @Shadow
    @Final
    private static Logger LOGGER;

    //? if <=1.21.1 {
    @WrapOperation(method = "lambda$save$0", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/IOUtilities;writeNbtCompressed(Lnet/minecraft/nbt/CompoundTag;Ljava/nio/file/Path;)V"))
    //?} else {
    /*@WrapOperation(method = "tryWrite", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/IOUtilities;writeNbtCompressed(Lnet/minecraft/nbt/CompoundTag;Ljava/nio/file/Path;)V"))
    *///?}
    private void logFileIfError(CompoundTag tag, Path path, Operation<Void> original) {
        try {
            original.call(tag, path);
        } catch (Throwable e) {
            LOGGER.error("File " + path.getFileName() + " not saved...", e);
            throw e;
        }
    }
}
//?}
