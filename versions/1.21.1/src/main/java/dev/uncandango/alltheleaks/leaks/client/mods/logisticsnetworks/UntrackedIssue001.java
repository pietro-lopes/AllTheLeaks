package dev.uncandango.alltheleaks.leaks.client.mods.logisticsnetworks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import me.almana.logisticsnetworks.client.LogisticsNodeRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "logisticsnetworks", versionRange = "[1.18.1,)", description = "Clears `LogisticsNodeRenderer#selectionLevel`, `cachedNodeList` and `nodesByAttachment` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle SELECTION_LEVEL;
    public static final VarHandle CACHED_NODE_LIST;
    public static final VarHandle NODES_BY_ATTACHMENT;

    static {
        SELECTION_LEVEL = ReflectionHelper.getFieldFromClass(LogisticsNodeRenderer.class, "selectionLevel",
                ClientLevel.class, true);
        CACHED_NODE_LIST = ReflectionHelper.getFieldFromClass(LogisticsNodeRenderer.class, "cachedNodeList",
                List.class, true);
        NODES_BY_ATTACHMENT = ReflectionHelper.getFieldFromClass(LogisticsNodeRenderer.class, "nodesByAttachment",
                Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearNodes);
    }

    // The renderer does the same, but only when the next node is rendered. Without a level it starts over by itself
    private void clearNodes(UpdateableLevel.RenderEnginesUpdated event) {
        SELECTION_LEVEL.set((ClientLevel) null);
        ((List<?>) CACHED_NODE_LIST.get()).clear();
        ((Map<?, ?>) NODES_BY_ATTACHMENT.get()).clear();
    }
}
