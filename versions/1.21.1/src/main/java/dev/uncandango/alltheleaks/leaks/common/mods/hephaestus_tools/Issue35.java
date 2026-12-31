package dev.uncandango.alltheleaks.leaks.common.mods.hephaestus_tools;

import com.titammods.hephaestus_tools.tools.helper.ToolCombat;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.lang.invoke.VarHandle;

@Issue(issueId = "#35", modId = "hephaestus_tools", versionRange = "[1.0.14,)", description = "Clears `ToolCombat#SWING` of the server thread after each tick, it is only used during an attack", suspects = {
        "com.titammods.hephaestus_tools.tools.helper.ToolCombat$Swing#player",
        "com.titammods.hephaestus_tools.tools.helper.ToolCombat$Swing#target" })
public class Issue35 {
    public static final VarHandle SWING;

    static {
        SWING = ReflectionHelper.getFieldFromClass(ToolCombat.class, "SWING", ThreadLocal.class, true);
    }

    public Issue35() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearSwing);
    }

    private void clearSwing(ServerTickEvent.Post event) {
        ((ThreadLocal<?>) SWING.get()).remove();
    }
}
