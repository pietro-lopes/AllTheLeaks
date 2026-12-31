package dev.uncandango.alltheleaks.leaks.client.mods.mts;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mcinterface1211.WrapperEntity;
import mcinterface1211.WrapperPlayer;
import minecrafttransportsimulator.mcinterface.IWrapperPlayer;
import minecrafttransportsimulator.systems.ControlSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.VarHandle;
import java.lang.ref.WeakReference;
import java.util.Map;

@Issue(modId = "mts", versionRange = "[25.0.0,)", description = "Clears the client wrappers and `ControlSystem#clientPlayer` that were set again after the level was unloaded, and the wrappers of entities that leave the level")
public class UntrackedIssue001 {
    public static final VarHandle ENTITY_CLIENT_WRAPPERS;
    public static final VarHandle PLAYER_CLIENT_WRAPPERS;
    public static final VarHandle CLIENT_PLAYER;

    static {
        ENTITY_CLIENT_WRAPPERS = ReflectionHelper.getFieldFromClass(WrapperEntity.class, "entityClientWrappers",
                Map.class, true);
        PLAYER_CLIENT_WRAPPERS = ReflectionHelper.getFieldFromClass(WrapperPlayer.class, "playerClientWrappers",
                Map.class, true);
        CLIENT_PLAYER = ReflectionHelper.getFieldFromClass(ControlSystem.class, "clientPlayer", IWrapperPlayer.class,
                true);
        // Skips this one too when the common one does not support the installed version
        ReflectionHelper.getClass(dev.uncandango.alltheleaks.leaks.common.mods.mts.UntrackedIssue001.class.getName());
    }

    private WeakReference<ClientLevel> lastLevel = new WeakReference<>(null);

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearClientWrappers);
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removeEntity);
    }

    @SuppressWarnings("unchecked")
    private void clearClientWrappers(UpdateableLevel.RenderEnginesUpdated event) {
        var level = event.getLevel();
        var last = lastLevel.get();
        // Only this one, the server uses the same map and can be changing it right now
        if (last != null && last != level)
            dev.uncandango.alltheleaks.leaks.common.mods.mts.UntrackedIssue001.removeWrapper(last);
        lastLevel = new WeakReference<>(level);
        ((Map<Entity, ?>) ENTITY_CLIENT_WRAPPERS.get()).keySet().removeIf(entity -> entity.level() != level);
        ((Map<Entity, ?>) PLAYER_CLIENT_WRAPPERS.get()).keySet().removeIf(entity -> entity.level() != level);
        // It is set again in the next tick with a player
        if (level == null)
            CLIENT_PLAYER.set((IWrapperPlayer) null);
    }

    // They are made again when needed
    private void removeEntity(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide())
            return;
        ((Map<?, ?>) ENTITY_CLIENT_WRAPPERS.get()).remove(event.getEntity());
        ((Map<?, ?>) PLAYER_CLIENT_WRAPPERS.get()).remove(event.getEntity());
    }

    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        ((Map<?, ?>) ENTITY_CLIENT_WRAPPERS.get()).remove(event.getOldPlayer());
        ((Map<?, ?>) PLAYER_CLIENT_WRAPPERS.get()).remove(event.getOldPlayer());
    }
}
