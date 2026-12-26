package dev.uncandango.alltheleaks.mixin.core.main.accessor;

import com.bobmowzie.mowziesmobs.client.model.tools.MMModelAnimator;
import com.ilexiconn.llibrary.server.animation.IAnimatedEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = MMModelAnimator.class, remap = false)
public interface MMModelAnimatorAccessor {
    @Accessor("entity")
    void atl$setEntity(IAnimatedEntity entity);
}
