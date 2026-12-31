package dev.uncandango.alltheleaks.leaks.client.mods.celestisynth;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import org.thecelestialworkshop.celestisynth.api.animation.player.CSAnimator;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Issue(modId = "celestisynth", versionRange = "[1.21.1-1.3.9,)", description = "Removes old players from `CSAnimator#animationData`, `otherAnimationData` and `mirroredAnimationData`")
public class UntrackedIssue001 {
    public static final VarHandle ANIMATION_DATA;
    public static final VarHandle OTHER_ANIMATION_DATA;
    public static final VarHandle MIRRORED_ANIMATION_DATA;

    static {
        ANIMATION_DATA = ReflectionHelper.getFieldFromClass(CSAnimator.class, "animationData", Map.class, true);
        OTHER_ANIMATION_DATA = ReflectionHelper.getFieldFromClass(CSAnimator.class, "otherAnimationData", Map.class,
                true);
        MIRRORED_ANIMATION_DATA = ReflectionHelper.getFieldFromClass(CSAnimator.class, "mirroredAnimationData",
                Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOldLevel);
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removeLeavingPlayer);
    }

    private void clearOldLevel(UpdateableLevel.RenderEnginesUpdated event) {
        removePlayers(player -> player.level() != event.getLevel());
    }

    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        removePlayers(player -> player == event.getOldPlayer());
    }

    // Other players, they get a new object when they come back
    private void removeLeavingPlayer(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof AbstractClientPlayer leaving)
            removePlayers(player -> player == leaving);
    }

    @SuppressWarnings("unchecked")
    private static void removePlayers(Predicate<AbstractClientPlayer> predicate) {
        for (var data : List.of(ANIMATION_DATA, OTHER_ANIMATION_DATA, MIRRORED_ANIMATION_DATA))
            ((Map<AbstractClientPlayer, ?>) data.get()).keySet().removeIf(predicate);
    }
}
