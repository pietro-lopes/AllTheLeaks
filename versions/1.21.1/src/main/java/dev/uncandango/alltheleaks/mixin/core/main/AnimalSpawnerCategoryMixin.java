package dev.uncandango.alltheleaks.mixin.core.main;

import de.ellpeck.naturesaura.compat.jei.AnimalSpawnerCategory;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = AnimalSpawnerCategory.class, remap = false)
public abstract class AnimalSpawnerCategoryMixin implements UpdateableLevel<AnimalSpawnerCategory> {
    @Shadow
    @Final
    private Map<EntityType<?>, Entity> entityCache;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void atl$registerInstance(CallbackInfo ci) {
        UpdateableLevel.register(this);
    }

    // The entities are created again when their recipe is drawn
    @Override
    public void atl$onClientLevelUpdated(@Nullable ClientLevel level) {
        this.entityCache.clear();
    }
}
