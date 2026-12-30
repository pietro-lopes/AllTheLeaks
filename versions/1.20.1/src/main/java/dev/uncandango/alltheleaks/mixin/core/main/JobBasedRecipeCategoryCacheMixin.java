package dev.uncandango.alltheleaks.mixin.core.main;

import com.google.common.cache.Cache;
import com.minecolonies.core.compatibility.jei.JobBasedRecipeCategory;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = JobBasedRecipeCategory.class, remap = false)
public abstract class JobBasedRecipeCategoryCacheMixin implements UpdateableLevel<JobBasedRecipeCategory<?>> {
    @Shadow
    @Final
    private static Cache<?, ?> citizenCache;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // The cache is shared, the categories of the fisherman and the florist don't override this
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        citizenCache.invalidateAll();
    }
}
