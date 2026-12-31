package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
//? if >1.20.1 {
import net.minecraft.server.ReloadableServerRegistries;
//?} else {
/*import net.minecraft.world.level.storage.loot.LootDataManager;
*///?}
import org.spongepowered.asm.mixin.Mixin;

//? if >1.20.1 {
@Mixin(ReloadableServerRegistries.Holder.class)
//?} else {
/*@Mixin(LootDataManager.class)
*///?}
public class LootTablesMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        //? if >1.20.1 {
        return ReloadableServerRegistries.Holder.class;
        //?} else {
        /*return LootDataManager.class;
        *///?}
    }
}
