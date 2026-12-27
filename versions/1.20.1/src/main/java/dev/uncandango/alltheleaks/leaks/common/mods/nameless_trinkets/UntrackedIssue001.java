package dev.uncandango.alltheleaks.leaks.common.mods.nameless_trinkets;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

@Issue(modId = "nameless_trinkets", versionRange = "[1.20.1-1.8.5,)", description = "Removes players that left from `BrokenAnkh#joiningPlayerQueue`")
public class UntrackedIssue001 {
    private static final VarHandle JOINING_PLAYERS = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.cozary.nameless_trinkets.items.trinkets.BrokenAnkh"), "joiningPlayerQueue",
            List.class, true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::onLogout);
        MinecraftForge.EVENT_BUS.addListener(this::onClone);
    }

    private void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity());
    }

    private void onClone(PlayerEvent.Clone event) {
        remove(event.getOriginal());
    }

    private static void remove(Player player) {
        ((List<?>) JOINING_PLAYERS.get()).removeIf(joining -> joining == player);
    }
}
