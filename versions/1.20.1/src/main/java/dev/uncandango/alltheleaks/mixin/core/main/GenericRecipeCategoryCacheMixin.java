package dev.uncandango.alltheleaks.mixin.core.main;

import com.google.common.cache.Cache;
import com.minecolonies.core.compatibility.jei.GenericRecipeCategory;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// JobBasedRecipeCategoryCacheMixin registers the instances, it is the parent class
@Mixin(value = GenericRecipeCategory.class, remap = false)
public abstract class GenericRecipeCategoryCacheMixin implements UpdateableLevel<GenericRecipeCategory> {
    @Shadow
    @Final
    private static Cache<?, ?> entityCache;

    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        entityCache.invalidateAll();
    }
}
