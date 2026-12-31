package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MultiPackResourceManager.class)
public class MultiPackResourceManagerMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        return MultiPackResourceManager.class;
    }
}
