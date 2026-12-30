package dev.uncandango.alltheleaks.leaks.client.mods.hephaestus_tools;

import com.titammods.hephaestus_tools.tools.helper.ToolCombat;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(issueId = "#35", modId = "hephaestus_tools", versionRange = "[1.0.14,)", description = "Clears `ToolCombat#SWING` of the render thread after each tick, it is only used during an attack")
public class Issue35 {
    public static final VarHandle SWING;

    static {
        SWING = ReflectionHelper.getFieldFromClass(ToolCombat.class, "SWING", ThreadLocal.class, true);
    }

    public Issue35() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearSwing);
    }

    private void clearSwing(ClientTickEvent.Post event) {
        ((ThreadLocal<?>) SWING.get()).remove();
    }
}
