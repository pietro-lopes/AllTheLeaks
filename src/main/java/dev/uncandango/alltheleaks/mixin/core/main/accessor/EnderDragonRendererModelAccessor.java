//? if <=1.21.1 {
/*package dev.uncandango.alltheleaks.mixin.core.main.accessor;

import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EnderDragonRenderer.DragonModel.class)
public interface EnderDragonRendererModelAccessor {
    @Accessor("entity")
    void atl$setEntity(EnderDragon dragon);
}
*///?}
