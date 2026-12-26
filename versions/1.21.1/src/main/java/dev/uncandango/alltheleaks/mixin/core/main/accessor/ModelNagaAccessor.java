package dev.uncandango.alltheleaks.mixin.core.main.accessor;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelNaga;
import com.bobmowzie.mowziesmobs.client.model.tools.dynamics.DynamicChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ModelNaga.class, remap = false)
public interface ModelNagaAccessor {
    @Accessor("tail")
    void atl$setTail(DynamicChain tail);
}
