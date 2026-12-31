package dev.uncandango.alltheleaks.leaks.client.mods.elenaidodge2;

import com.elenai.elenaidodge2.client.animation.DodgeAnimator;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "elenaidodge2", versionRange = "[1.1,)", description = "Removes client players from `DodgeAnimator#animationData` on client level unload and clone and when they leave the level")
public class UntrackedIssue001 {
    /** Its values are a class of Player Animator */
    public static final VarHandle ANIMATION_DATA;

    static {
        ANIMATION_DATA = ReflectionHelper.getFieldFromClass(DodgeAnimator.class, "animationData", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removePlayersOfLevel);
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removePlayer);
    }

    private void removePlayersOfLevel(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide())
            players().keySet().removeIf(player -> ((Entity) player).level() == event.getLevel());
    }

    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        players().remove(event.getOldPlayer());
    }

    private void removePlayer(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide())
            players().remove(event.getEntity());
    }

    private static Map<?, ?> players() {
        return (Map<?, ?>) ANIMATION_DATA.get();
    }
}
