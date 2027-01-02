package dev.uncandango.alltheleaks.leaks.common.mods.easy_mob_farm;

import de.markusbordihn.easymobfarm.loot.LootManager;
import de.markusbordihn.easymobfarm.server.player.FakePlayer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "easy_mob_farm", versionRange = "[8.1.0,)", description = "Clears `LootManager#fakePlayer` when the server stops, the mod creates a new one when it needs it")
public class UntrackedIssue001 {
    public static final VarHandle FAKE_PLAYER;

    static {
        FAKE_PLAYER = ReflectionHelper.getFieldFromClass(LootManager.class, "fakePlayer", FakePlayer.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearFakePlayer);
    }

    private void clearFakePlayer(ServerStoppedEvent event) {
        FAKE_PLAYER.set((FakePlayer) null);
    }
}
