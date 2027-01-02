package dev.uncandango.alltheleaks.leaks.client.mods.diegesis;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "diegesis", versionRange = "[1.0.0-beta.20,)", description = "Clears `Book#worked` on level update and client player clone, its station holds the level and the player", suspects = {
        "com.pockyl.diegesis.api.client.book.Book#worked", "com.pockyl.diegesis.api.client.book.Book#station" })
public class UntrackedIssue002 {
    private static final VarHandle WORKED;

    static {
        var book = ReflectionHelper.getClass("com.pockyl.diegesis.api.client.book.Book");
        WORKED = ReflectionHelper.getFieldFromClass(book, "worked", book, true);
    }

    public UntrackedIssue002() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOldLevel);
        MinecraftForge.EVENT_BUS.addListener(this::clearOldPlayer);
    }

    private void clearOldLevel(UpdateableLevel.RenderEnginesUpdated event) {
        WORKED.set((Object) null);
    }

    private void clearOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        WORKED.set((Object) null);
    }
}
