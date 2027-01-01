package dev.uncandango.alltheleaks.leaks.client.mods.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.lib.AbilityCache;
import com.blakebr0.mysticalagriculture.handler.AugmentHandler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.Set;

@Issue(modId = "mysticalagriculture", versionRange = "[7.0.15,)", description = "Removes the players of the client from `AbilityCache#cache` when they leave the level, and on client level update and player clone. The mod only does it on the server")
public class UntrackedIssue001 {
    private static final VarHandle ABILITY_CACHE;
    private static final VarHandle CACHE;

    static {
        ABILITY_CACHE = ReflectionHelper.getFieldFromClass(AugmentHandler.class, "ABILITY_CACHE", AbilityCache.class,
                true);
        CACHE = ReflectionHelper.getFieldFromClass(AbilityCache.class, "cache", Map.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(AbilityCache.class, "getCachedAbilities",
                MethodType.methodType(Set.class, Player.class), false);
        ReflectionHelper.getMethodFromClass(AbilityCache.class, "removeQuietly",
                MethodType.methodType(void.class, String.class, Player.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeLeaving);
        gameBus.addListener(this::removeOnLevelUpdate);
        gameBus.addListener(this::removeOnClone);
    }

    // The next tick of a player that still has the augments adds them again
    private void removeLeaving(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() || !(event.getEntity() instanceof Player player))
            return;
        var cache = (AbilityCache) ABILITY_CACHE.get();
        for (var augment : cache.getCachedAbilities(player))
            cache.removeQuietly(augment, player);
    }

    private void removeOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        removeClientPlayers();
    }

    private void removeOnClone(ClientPlayerNetworkEvent.Clone event) {
        removeClientPlayers();
    }

    // The server uses the same cache, the keys are like "Name:true" for the client and "Name:false" for the server
    private static void removeClientPlayers() {
        var cache = (Map<String, Map<String, Runnable>>) CACHE.get((AbilityCache) ABILITY_CACHE.get());
        for (var players : cache.values())
            players.keySet().removeIf(key -> key.endsWith(":true"));
    }
}
