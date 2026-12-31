package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import mezz.jei.library.runtime.JeiRuntime;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = JeiRuntime.class, remap = false)
public class JeiRuntimeMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        return JeiRuntime.class;
    }
}
