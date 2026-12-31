package dev.uncandango.alltheleaks.leaks.client.mods.blockui;

import com.ldtteam.blockui.Loader;
import com.ldtteam.blockui.PaneParams;
import com.ldtteam.blockui.views.View;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "blockui", versionRange = "[1.20.1-1.0.186-beta,)", description = "Clears the parent views of `Loader#xmlCache` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle INSTANCE;
    public static final VarHandle XML_CACHE;
    public static final VarHandle CHILDREN;

    static {
        INSTANCE = ReflectionHelper.getFieldFromClass(Loader.class, "INSTANCE", Loader.class, true);
        XML_CACHE = ReflectionHelper.getFieldFromClass(Loader.class, "xmlCache", Map.class, false);
        CHILDREN = ReflectionHelper.getFieldFromClass(PaneParams.class, "children", List.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(PaneParams.class, "setParentView",
                MethodType.methodType(void.class, View.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearParentViews);
    }

    // The layouts are kept until the resources reload, each with the last window it was used for. BlockUI sets the
    // parent again whenever it creates a pane
    private void clearParentViews(UpdateableLevel.RenderEnginesUpdated event) {
        var layouts = (Map<?, ?>) XML_CACHE.get((Loader) INSTANCE.get());
        layouts.values().forEach(layout -> clearParentView((PaneParams) layout));
    }

    // Reads the field because PaneParams#getChildren parses the children that were not used yet
    private static void clearParentView(PaneParams params) {
        params.setParentView(null);
        ((List<?>) CHILDREN.get(params)).forEach(child -> clearParentView((PaneParams) child));
    }
}
