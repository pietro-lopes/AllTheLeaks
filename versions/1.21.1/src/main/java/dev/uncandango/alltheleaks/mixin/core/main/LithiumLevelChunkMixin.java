package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.caffeinemc.mods.lithium.common.world.GameEventDispatcherStorage;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// Applied after the one of Lithium, which adds the method
@Mixin(value = LevelChunk.class, priority = 1500)
public abstract class LithiumLevelChunkMixin {
    @Shadow
    private boolean loaded;

    // Lithium only checks that there is a chunk in the position, which can be a newer one.
    // The method is missing when mixin.world.game_events is off in the config of Lithium
    @WrapWithCondition(method = "setGameEventListenerRegistrySections", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/lithium/common/world/GameEventDispatcherStorage;replace(JLit/unimi/dsi/fastutil/ints/Int2ObjectMap;)V"), require = 0)
    private boolean atl$onlyWhenLoaded(GameEventDispatcherStorage storage, long pos,
            Int2ObjectMap<GameEventListenerRegistry> sections) {
        return this.loaded;
    }
}
