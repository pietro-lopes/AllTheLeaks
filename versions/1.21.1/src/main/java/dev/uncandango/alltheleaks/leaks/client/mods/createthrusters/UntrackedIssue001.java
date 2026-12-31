package dev.uncandango.alltheleaks.leaks.client.mods.createthrusters;

import com.rieno.gadgetsandgizmos.lib.client.render.DiagramRenderer;
import com.rieno.gadgetsandgizmos.neoforge.client.CTPhysicsGogglesClient;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "createthrusters", versionRange = "[2.2.4,)", description = "Closes `CTPhysicsGogglesClient#diagramRenderer` when the client level changes",
        suspects = {"com.rieno.gadgetsandgizmos.lib.client.render.SimulatedDiagramMiniRenderer#clientSubLevel",
                "com.rieno.gadgetsandgizmos.lib.client.render.SimulatedDiagramMiniRenderer#screen",
                "dev.simulated_team.simulated.content.entities.diagram.screen.DiagramScreen#subLevel",
                "dev.simulated_team.simulated.content.entities.diagram.screen.DiagramScreen#diagram"},
        through = "createthrusters")
public class UntrackedIssue001 {
    public static final VarHandle DIAGRAM_RENDERER;

    static {
        DIAGRAM_RENDERER = ReflectionHelper.getFieldFromClass(CTPhysicsGogglesClient.class, "diagramRenderer", DiagramRenderer.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(DiagramRenderer.class, "close",
                MethodType.methodType(void.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::closeDiagram);
    }

    // The mod only does this while there is no level
    private void closeDiagram(UpdateableLevel.RenderEnginesUpdated event) {
        var renderer = (DiagramRenderer) DIAGRAM_RENDERER.get();
        if (renderer != null)
            renderer.close();
    }
}
