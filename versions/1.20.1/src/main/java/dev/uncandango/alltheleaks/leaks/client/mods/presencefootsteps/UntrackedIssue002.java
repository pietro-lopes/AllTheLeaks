package dev.uncandango.alltheleaks.leaks.client.mods.presencefootsteps;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

// Another port of the mod, its versions start again at 1.0.0
@Issue(modId = "presencefootsteps", versionRange = "[1.0.0,1.1.0)", mixins = { "main.DelayedSoundPlayerMixin",
        "main.PFSolverMixin" }, description = "Clears `StepSoundSource$Helper#cache`, `DelayedSoundPlayer#pending` and `PFSolver#associationCache` on client level update and clone. The mod only does it in events of the server")
public class UntrackedIssue002 {
    public static final VarHandle CACHE;

    static {
        CACHE = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("eu.ha3.presencefootsteps.sound.StepSoundSource$Helper"), "cache", Map.class,
                true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) CACHE.get()).clear();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        ((Map<?, ?>) CACHE.get()).remove(event.getOldPlayer());
    }
}
