package dev.uncandango.alltheleaks.leaks.common.mods.mts;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mcinterface1211.WrapperEntity;
import mcinterface1211.WrapperPlayer;
import mcinterface1211.WrapperWorld;
import minecrafttransportsimulator.baseclasses.EntityManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

@Issue(modId = "mts", versionRange = "[25.0.0,)", mixins = "main.WrapperWorldMixin", description = "Uses one listener for all `WrapperWorld` instead of one for each level that is never unregistered, removes unloaded levels from `EntityManager#managers`, and clears the server wrappers when the server stops and when their entity leaves the level, and the helper entities of players that log out", suspects = {
        "mcinterface1211.WrapperWorld#playerServerGunBuilders",
        "mcinterface1211.WrapperWorld#world" })
public class UntrackedIssue001 {
    public static final VarHandle WORLD_WRAPPERS;
    public static final VarHandle PLAYER_FOLLOWERS;
    public static final VarHandle PLAYER_GUN_BUILDERS;
    public static final VarHandle TICKS_SINCE_JOIN;
    public static final VarHandle ENTITY_SERVER_WRAPPERS;
    public static final VarHandle PLAYER_SERVER_WRAPPERS;
    public static final VarHandle MANAGERS;
    public static final VarHandle MANAGERS_TO_HOTLOAD;
    private static final AtomicBoolean REGISTERED = new AtomicBoolean();

    static {
        WORLD_WRAPPERS = ReflectionHelper.getFieldFromClass(WrapperWorld.class, "worldWrappers", Map.class, true);
        PLAYER_FOLLOWERS = ReflectionHelper.getFieldFromClass(WrapperWorld.class, "playerFollowers", Map.class, true);
        PLAYER_GUN_BUILDERS = ReflectionHelper.getFieldFromClass(WrapperWorld.class, "playerServerGunBuilders",
                Map.class, false);
        TICKS_SINCE_JOIN = ReflectionHelper.getFieldFromClass(WrapperWorld.class, "ticksSincePlayerJoin", Map.class,
                false);
        ENTITY_SERVER_WRAPPERS = ReflectionHelper.getFieldFromClass(WrapperEntity.class, "entityServerWrappers",
                Map.class, true);
        PLAYER_SERVER_WRAPPERS = ReflectionHelper.getFieldFromClass(WrapperPlayer.class, "playerServerWrappers",
                Map.class, true);
        MANAGERS = ReflectionHelper.getFieldFromClass(EntityManager.class, "managers", List.class, true);
        MANAGERS_TO_HOTLOAD = ReflectionHelper.getFieldFromClass(EntityManager.class, "managersToHotload", Set.class,
                true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(WrapperWorld.class, "onIVWorldTickPost",
                MethodType.methodType(void.class, LevelTickEvent.Post.class), false);
        ReflectionHelper.getMethodFromClass(WrapperWorld.class, "onIVWorldTickPre",
                MethodType.methodType(void.class, LevelTickEvent.Pre.class), false);
        ReflectionHelper.getMethodFromClass(WrapperWorld.class, "onIVWorldUnload",
                MethodType.methodType(void.class, LevelEvent.Unload.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearServerWrappers);
        gameBus.addListener(this::removeEntity);
        gameBus.addListener(this::removeHelpers);
    }

    /**
     * Called by the mixin instead of registering the wrapper, so the events are never handled twice. Unregistering it
     * later is not enough, the bus keeps its old listeners until the same event is posted again
     */
    public static void registerSharedListener() {
        if (!REGISTERED.compareAndSet(false, true))
            return;
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(LevelTickEvent.Pre.class, event -> {
            var wrapper = getWrapper(event.getLevel());
            if (wrapper != null)
                wrapper.onIVWorldTickPre(event);
        });
        gameBus.addListener(LevelTickEvent.Post.class, event -> {
            var wrapper = getWrapper(event.getLevel());
            if (wrapper != null)
                wrapper.onIVWorldTickPost(event);
        });
        gameBus.addListener(LevelEvent.Unload.class, event -> {
            var wrapper = getWrapper(event.getLevel());
            if (wrapper != null) {
                wrapper.onIVWorldUnload(event);
                removeManager(wrapper);
            }
        });
    }

    private static WrapperWorld getWrapper(LevelAccessor level) {
        return (WrapperWorld) ((Map<?, ?>) WORLD_WRAPPERS.get()).get(level);
    }

    /** Some wrappers are created again after their level was unloaded */
    public static void removeWrapper(Level level) {
        var wrapper = ((Map<?, ?>) WORLD_WRAPPERS.get()).remove(level);
        if (wrapper != null)
            removeManager(wrapper);
    }

    private static void removeManager(Object wrapper) {
        ((List<?>) MANAGERS.get()).remove(wrapper);
        ((Set<?>) MANAGERS_TO_HOTLOAD.get()).remove(wrapper);
    }

    // They are made again when needed
    private void removeEntity(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide())
            return;
        ((Map<?, ?>) ENTITY_SERVER_WRAPPERS.get()).remove(event.getEntity());
        ((Map<?, ?>) PLAYER_SERVER_WRAPPERS.get()).remove(event.getEntity());
    }

    // The helpers are discarded by then, but only looked at again when the player is back
    private void removeHelpers(PlayerEvent.PlayerLoggedOutEvent event) {
        var uuid = event.getEntity().getUUID();
        ((Map<?, ?>) PLAYER_FOLLOWERS.get()).remove(uuid);
        for (var level : event.getEntity().getServer().getAllLevels()) {
            var wrapper = getWrapper(level);
            if (wrapper == null)
                continue;
            ((Map<?, ?>) PLAYER_GUN_BUILDERS.get(wrapper)).remove(uuid);
            ((Map<?, ?>) TICKS_SINCE_JOIN.get(wrapper)).remove(uuid);
        }
    }

    private void clearServerWrappers(ServerStoppedEvent event) {
        event.getServer().getAllLevels().forEach(UntrackedIssue001::removeWrapper);
        ((Map<?, ?>) PLAYER_FOLLOWERS.get()).clear();
        ((Map<?, ?>) ENTITY_SERVER_WRAPPERS.get()).clear();
        ((Map<?, ?>) PLAYER_SERVER_WRAPPERS.get()).clear();
    }
}
