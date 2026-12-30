package dev.uncandango.alltheleaks.mixin.core.main.accessor;

import net.magister.liberanimalium.render.RenderContext;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RenderContext.class, remap = false)
public interface FaunaRenderContextAccessor {
    @Accessor("animatable")
    void atl$setAnimatable(Entity entity);
}
