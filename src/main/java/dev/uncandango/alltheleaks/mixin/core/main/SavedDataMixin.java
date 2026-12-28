package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.nbt.CompoundTag;
//? if <=1.21.1 {
/*import net.minecraft.world.level.saveddata.SavedData;
*///?} else {
import net.minecraft.world.level.storage.SavedDataStorage;
//?}
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

//? if <=1.20.1 {
/*import java.io.File;
*///?} else {
import java.nio.file.Path;
//?}

//? if <=1.21.1 {
/*@Mixin(SavedData.class)
*///?} else {
@Mixin(SavedDataStorage.class)
//?}
public class SavedDataMixin {
    @Shadow
    @Final
    private static Logger LOGGER;

    //? if <=1.20.1 {
    /*@WrapOperation(method = "save(Ljava/io/File;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NbtIo;writeCompressed(Lnet/minecraft/nbt/CompoundTag;Ljava/io/File;)V"))
    private void logFileIfError(CompoundTag tag, File file, Operation<Void> original) {
        try {
            original.call(tag, file);
        } catch (Throwable e) {
            LOGGER.error("File " + file.getName() + " not saved...", e);
            throw e;
        }
    }
    *///?} else {
    //? if <=1.21.1 {
    /*@WrapOperation(method = "lambda$save$0", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/IOUtilities;writeNbtCompressed(Lnet/minecraft/nbt/CompoundTag;Ljava/nio/file/Path;)V"))
    *///?} else {
    @WrapOperation(method = "tryWrite", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/IOUtilities;writeNbtCompressed(Lnet/minecraft/nbt/CompoundTag;Ljava/nio/file/Path;)V"))
    //?}
    private void logFileIfError(CompoundTag tag, Path path, Operation<Void> original) {
        try {
            original.call(tag, path);
        } catch (Throwable e) {
            LOGGER.error("File " + path.getFileName() + " not saved...", e);
            throw e;
        }
    }
    //?}
}
