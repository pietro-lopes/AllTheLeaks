package dev.uncandango.alltheleaks.leaks.common.mods.customnpcs;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Issue(modId = "customnpcs", versionRange = "[1.21.1.20241224,)", suspects = {
        "noppes.npcs.entity.EntityNPCInterface#GenericPlayer", "noppes.npcs.entity.EntityNPCInterface#CommandPlayer",
        "noppes.npcs.entity.EntityNPCInterface#ChatEventPlayer", "noppes.npcs.util.GameProfileAlt#npc",
        "noppes.npcs.api.wrapper.WrapperNpcAPI#worldCache", "noppes.npcs.NBTTags#server",
        "noppes.npcs.controllers.data.MarkData#dataMap",
        "noppes.npcs.controllers.data.PlayerData#dataMap" }, description = "Clears the fake players of `EntityNPCInterface`, the last NPC in their profiles, the data of players and marked mobs, `NBTTags#server` and `WrapperNpcAPI#worldCache` when the server has stopped")
public class UntrackedIssue001 {
    private static final List<VarHandle> PLAYERS;
    private static final List<VarHandle> PROFILES;
    private static final VarHandle PROFILE_NPC;
    private static final MethodHandle CLEAR_CACHE;
    private static final VarHandle SERVER;
    private static final VarHandle MARKS;
    private static final VarHandle PLAYER_DATA;

    static {
        var npc = ReflectionHelper.getClass("noppes.npcs.entity.EntityNPCInterface");
        var profile = ReflectionHelper.getClass("noppes.npcs.util.GameProfileAlt");
        PLAYERS = Stream.of("GenericPlayer", "CommandPlayer", "ChatEventPlayer").map(name -> ReflectionHelper
                .getFieldFromClass(npc, name, FakePlayer.class, true)).toList();
        PROFILES = Stream.of("GenericProfile", "CommandProfile", "ChatEventProfile").map(name -> ReflectionHelper
                .getFieldFromClass(npc, name, profile, true)).toList();
        PROFILE_NPC = ReflectionHelper.getFieldFromClass(profile, "npc", npc, false);
        CLEAR_CACHE = ReflectionHelper.getMethodFromClass(
                ReflectionHelper.getClass("noppes.npcs.api.wrapper.WrapperNpcAPI"), "clearCache",
                MethodType.methodType(void.class), true);
        SERVER = ReflectionHelper.getFieldFromClass(ReflectionHelper.getClass("noppes.npcs.NBTTags"), "server",
                MinecraftServer.class, true);
        MARKS = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("noppes.npcs.controllers.data.MarkData"), "dataMap", Map.class, true);
        PLAYER_DATA = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("noppes.npcs.controllers.data.PlayerData"), "dataMap", Map.class, true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearLevels);
    }

    // The mod makes the players again when the next server starts, and clears the cache then
    private void clearLevels(ServerStoppedEvent event) {
        PLAYERS.forEach(player -> player.set((Object) null));
        PROFILES.forEach(profile -> PROFILE_NPC.set((Object) profile.get(), (Object) null));
        SERVER.compareAndSet(event.getServer(), (MinecraftServer) null);
        // By entity id, which another entity has in the next world
        ((Map<?, ?>) MARKS.get()).clear();
        ((Map<?, ?>) PLAYER_DATA.get()).clear();
        try {
            CLEAR_CACHE.invoke();
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Error while clearing the level cache of CustomNPCs", e);
        }
    }
}
