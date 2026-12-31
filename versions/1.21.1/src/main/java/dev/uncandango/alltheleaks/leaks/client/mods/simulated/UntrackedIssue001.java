package dev.uncandango.alltheleaks.leaks.client.mods.simulated;

import dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import foundry.veil.impl.client.render.perspective.LevelPerspectiveCamera;
import net.minecraft.client.Camera;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "simulated", versionRange = "[1.3.3,)", description = "Clears the level and the entity of `SimpleSubLevelGroupRenderer#CAMERA` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle CAMERA;

    static {
        CAMERA = ReflectionHelper.getFieldFromClass(SimpleSubLevelGroupRenderer.class, "CAMERA",
                LevelPerspectiveCamera.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearCamera);
    }

    // The camera is set up again each time it is used
    private void clearCamera(UpdateableLevel.RenderEnginesUpdated event) {
        var camera = (Camera) CAMERA.get();
        camera.level = null;
        camera.entity = null;
    }
}
