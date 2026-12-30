package dev.uncandango.alltheleaks.leaks.client.mods.appliedsticks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mrbysco.constructionstick.stick.StickJob;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(issueId = "#4", modId = "appliedsticks", versionRange = "[1.2.1,)", description = "Clears `ClientEvents#stickJob` when the client level or player changes")
public class Issue4 {
    public static final VarHandle STICK_JOB;

    static {
        // By name, the class is package-private
        STICK_JOB = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.benbenlaw.appliedsticks.event.ClientEvents"), "stickJob",
                StickJob.class, true);
    }

    public Issue4() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLevelUpdate);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        STICK_JOB.set((StickJob) null);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        STICK_JOB.set((StickJob) null);
    }
}
