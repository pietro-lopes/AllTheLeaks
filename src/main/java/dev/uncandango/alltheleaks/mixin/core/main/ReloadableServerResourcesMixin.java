package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.server.ReloadableServerResources;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ReloadableServerResources.class)
public class ReloadableServerResourcesMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        return ReloadableServerResources.class;
    }
}
