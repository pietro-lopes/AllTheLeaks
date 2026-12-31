package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.core.main.accessor.TextureManagerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import net.threetag.palladium.client.dynamictexture.transformer.TransformedTexture;
import net.threetag.palladium.util.context.DataContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.function.Function;

@Mixin(value = TransformedTexture.class, remap = false)
public class TransformedTextureMixin {
    @Shadow
    @Final
    @Mutable
    private DataContext context;
    @Shadow
    @Final
    @Mutable
    private Function<String, String> stringConverter;

    // Loaded again by a resource reload. Without its context it is released instead, and made again when it is needed
    @Inject(method = "load", at = @At("HEAD"), cancellable = true, remap = true)
    private void atl$releaseLoaded(ResourceManager resourceManager, CallbackInfo ci) {
        if (this.context != null)
            return;
        ci.cancel();
        // Later, the reload goes through the textures now
        Minecraft.getInstance().tell(() -> {
            var manager = Minecraft.getInstance().getTextureManager();
            ((TextureManagerAccessor) manager).atl$getByPath().entrySet().stream()
                    .filter(entry -> (Object) entry.getValue() == this).map(Map.Entry::getKey).toList()
                    .forEach(manager::release);
        });
    }

    // It is loaded with the same call, so this runs after it
    @Inject(method = "load", at = @At("RETURN"), remap = true)
    private void atl$clearContext(ResourceManager resourceManager, CallbackInfo ci) {
        Minecraft.getInstance().execute(() -> {
            this.context = null;
            this.stringConverter = null;
        });
    }
}
