package dev.uncandango.alltheleaks.leaks.common.mods.archeryexp;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "archeryexp", versionRange = "[1.0.7,)", suspects = {
        "org.infernalstudios.archeryexp.ArcheryExpansion#BOW_STAT_PLAYER_LIST" }, description = "Removes players from `ArcheryExpansion#BOW_STAT_PLAYER_LIST` when they leave or respawn")
public class UntrackedIssue001 {
    private static final VarHandle BOW_STAT_PLAYER_LIST;

    static {
        BOW_STAT_PLAYER_LIST = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("org.infernalstudios.archeryexp.ArcheryExpansion"), "BOW_STAT_PLAYER_LIST",
                Set.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::forgetOnLogout);
        MinecraftForge.EVENT_BUS.addListener(this::forgetOnClone);
    }

    private void forgetOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        forget(event.getEntity());
    }

    private void forgetOnClone(PlayerEvent.Clone event) {
        forget(event.getOriginal());
    }

    private static void forget(Player player) {
        ((Set<?>) BOW_STAT_PLAYER_LIST.get()).remove(player);
    }
}
