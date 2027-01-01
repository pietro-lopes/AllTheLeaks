package dev.uncandango.alltheleaks.leaks.common.mods.customnpcs;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.stream.Stream;

@Issue(modId = "customnpcs", versionRange = "[1.20.1.20240629,)", suspects = {
        "noppes.npcs.entity.EntityNPCInterface#GenericPlayer", "noppes.npcs.entity.EntityNPCInterface#CommandPlayer",
        "noppes.npcs.entity.EntityNPCInterface#ChatEventPlayer", "noppes.npcs.util.GameProfileAlt#npc",
        "noppes.npcs.api.wrapper.WrapperNpcAPI#worldCache" }, description = "Clears the fake players of `EntityNPCInterface`, the last NPC in their profiles and `WrapperNpcAPI#worldCache` when the server has stopped")
public class UntrackedIssue003 {
    private static final List<VarHandle> PLAYERS;
    private static final List<VarHandle> PROFILES;
    private static final VarHandle PROFILE_NPC;
    private static final MethodHandle CLEAR_CACHE;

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
    }

    public UntrackedIssue003() {
        MinecraftForge.EVENT_BUS.addListener(this::clearLevels);
    }

    // The mod makes the players again when the next server starts, and clears the cache then
    private void clearLevels(ServerStoppedEvent event) {
        PLAYERS.forEach(player -> player.set((Object) null));
        PROFILES.forEach(profile -> PROFILE_NPC.set((Object) profile.get(), (Object) null));
        try {
            CLEAR_CACHE.invoke();
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Error while clearing the level cache of CustomNPCs", e);
        }
    }
}
