package dev.uncandango.alltheleaks.leaks.client.mods.logisticsnetworks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import me.almana.logisticsnetworks.render.LogisticsNodeRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "logisticsnetworks", versionRange = "[1.14.0,)", description = "Clears `LogisticsNodeRenderer#selectionLevel` and `LogisticsNodeRenderer#nodesByAttachedPos` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle SELECTION_LEVEL;
    public static final VarHandle NODES_BY_ATTACHED_POS;
    public static final VarHandle LAST_LOOKUP_TICK;

    static {
        SELECTION_LEVEL = ReflectionHelper.getFieldFromClass(LogisticsNodeRenderer.class, "selectionLevel",
                ClientLevel.class, true);
        NODES_BY_ATTACHED_POS = ReflectionHelper.getFieldFromClass(LogisticsNodeRenderer.class, "nodesByAttachedPos",
                Map.class, true);
        LAST_LOOKUP_TICK = ReflectionHelper.getFieldFromClass(LogisticsNodeRenderer.class, "lastLookupTick", long.class,
                true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLastLevel);
    }

    // Both are only updated when a node is rendered, so they stay when there is no node in the new level
    private void clearLastLevel(UpdateableLevel.RenderEnginesUpdated event) {
        SELECTION_LEVEL.set((ClientLevel) null);
        ((Map<?, ?>) NODES_BY_ATTACHED_POS.get()).clear();
        LAST_LOOKUP_TICK.set(Long.MIN_VALUE);
    }
}
