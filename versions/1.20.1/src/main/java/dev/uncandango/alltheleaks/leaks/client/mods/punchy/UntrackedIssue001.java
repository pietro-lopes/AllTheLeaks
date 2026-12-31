package dev.uncandango.alltheleaks.leaks.client.mods.punchy;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "punchy", versionRange = "[3.2b,)", description = "Clears `ItemDraws$Now#player` and `ItemDraws$Now#stack` of `ItemDraws#NOW` on client clone and client level update")
public class UntrackedIssue001 {
    public static final VarHandle NOW;
    public static final VarHandle PLAYER;
    public static final VarHandle STACK;

    static {
        var now = ReflectionHelper.getClass("punchy.client.api.ItemDraws$Now");
        NOW = ReflectionHelper.getFieldFromClass(ReflectionHelper.getClass("punchy.client.api.ItemDraws"), "NOW", now,
                true);
        PLAYER = ReflectionHelper.getFieldFromClass(now, "player", Object.class, false);
        STACK = ReflectionHelper.getFieldFromClass(now, "stack", Object.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLevelUpdate);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        clear();
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        clear();
    }

    // The mod sets both again each time that it draws an item
    private static void clear() {
        var now = (Object) NOW.get();
        PLAYER.set(now, (Object) null);
        STACK.set(now, (Object) null);
    }
}
