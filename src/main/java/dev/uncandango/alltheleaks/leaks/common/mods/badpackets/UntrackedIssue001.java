package dev.uncandango.alltheleaks.leaks.common.mods.badpackets;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import lol.bai.badpackets.impl.registry.ChannelRegistry;
//? if <=1.20.1 {
/*import lol.bai.badpackets.impl.handler.ServerPacketHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
*///?} else {
import lol.bai.badpackets.impl.handler.ServerPlayPacketHandler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import java.lang.invoke.VarHandle;
import java.util.Set;
//? if >1.20.1 {
import java.util.concurrent.locks.ReentrantReadWriteLock;
//?}

//? if <=1.20.1 {
/*@Issue(modId = "badpackets", versionRange = "[0.4.1,)", description = "Removes the handlers of fake players from `ChannelRegistry#handlers` when their level unloads, and clears it on server stopped")
*///?} else {
@Issue(modId = "badpackets", versionRange = "[0.8.1,)", description = "Removes the handlers of fake players from `ChannelRegistry#handlers` when their level unloads, and clears it on server stopped")
//?}
public class UntrackedIssue001 {
    public static final VarHandle HANDLERS;
    private static final VarHandle LISTENER;
    //? if <=1.20.1 {
    /*private static final ChannelRegistry REGISTRY = ChannelRegistry.C2S;
    *///?} else {
    private static final ChannelRegistry REGISTRY = ChannelRegistry.PLAY_C2S;
    private static final VarHandle LOCKS;
    //?}

    public UntrackedIssue001() {
        //? if <=1.20.1 {
        /*var gameBus = MinecraftForge.EVENT_BUS;
        *///?} else {
        var gameBus = NeoForge.EVENT_BUS;
        //?}
        gameBus.addListener(this::clearPacketsFromHandler);
        gameBus.addListener(this::removeHandlersOfLevel);
    }

    static {
        HANDLERS = ReflectionHelper.getFieldFromClass(ChannelRegistry.class, "handlers", Set.class, false);
        //? if <=1.20.1 {
        /*LISTENER = ReflectionHelper.getFieldFromClass(ServerPacketHandler.class, "handler", ServerGamePacketListenerImpl.class, false);
        *///?} else {
        LISTENER = ReflectionHelper.getFieldFromClass(ServerPlayPacketHandler.class, "handler", ServerGamePacketListenerImpl.class, false);
        LOCKS = ReflectionHelper.getFieldFromClass(ChannelRegistry.class, "locks", ReentrantReadWriteLock.class, false);
        //?}
    }

    private void clearPacketsFromHandler(ServerStoppedEvent event) {
        ((Set) HANDLERS.get(REGISTRY)).clear();
    }

    // Fake players never disconnect, so their handlers would keep temporary levels until the server stops
    private void removeHandlersOfLevel(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level))
            return;
        var handlers = (Set<?>) HANDLERS.get(REGISTRY);
        //? if <=1.20.1 {
        /*handlers.removeIf(handler -> handler instanceof ServerPacketHandler server && isInLevel(server, level));
        *///?} else {
        var lock = ((ReentrantReadWriteLock) LOCKS.get(REGISTRY)).writeLock();
        lock.lock();
        try {
            handlers.removeIf(handler -> handler instanceof ServerPlayPacketHandler server && isInLevel(server, level));
        } finally {
            lock.unlock();
        }
        //?}
    }

    private static boolean isInLevel(Object handler, ServerLevel level) {
        var player = ((ServerGamePacketListenerImpl) LISTENER.get(handler)).player;
        return player instanceof FakePlayer && player.level() == level;
    }
}
