package dev.uncandango.alltheleaks.leaks.client.mods.modonomicon;

import com.klikli_dev.modonomicon.client.render.MultiblockPreviewRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "modonomicon", versionRange = "[1.123.2,)", description = "Clears the level and the block entities of `MultiblockPreviewRenderer` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle BLOCK_ENTITY_CACHE;

    static {
        BLOCK_ENTITY_CACHE = ReflectionHelper.getFieldFromClass(MultiblockPreviewRenderer.class, "blockEntityCache",
                Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearPreview);
    }

    // The preview stays as it is, the renderer sets the level and creates the block entities again
    private void clearPreview(UpdateableLevel.RenderEnginesUpdated event) {
        var multiblock = MultiblockPreviewRenderer.getMultiblock();
        if (multiblock != null)
            multiblock.setLevel(null);
        ((Map<?, ?>) BLOCK_ENTITY_CACHE.get()).clear();
    }
}
