package dev.uncandango.alltheleaks.leaks.common.mods.dcsharp;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import java.util.Map;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "dcsharp", versionRange = "[1.7.0,)", description = "Clears the script engines that the mod adds to `ScriptController#dcsharp$engineCache` when the server stops, they keep the NPCs of the scripts")
public class UntrackedIssue001 {
    private static final VarHandle CONTROLLER = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.controllers.ScriptController"), "Instance",
            ReflectionHelper.getClass("noppes.npcs.controllers.ScriptController"), true);
    private static final VarHandle ENGINES = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.controllers.ScriptController"), "dcsharp$engineCache", Map.class,
            false);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearEngines);
    }

    private void clearEngines(ServerStoppedEvent event) {
        var controller = (Object) CONTROLLER.get();
        if (controller != null)
            ((Map<?, ?>) ENGINES.get(controller)).clear();
    }
}
